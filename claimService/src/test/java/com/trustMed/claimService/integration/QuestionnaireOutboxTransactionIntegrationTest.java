package com.trustMed.claimService.integration;

import static org.junit.jupiter.api.Assertions.*;

import java.time.Instant;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.TransactionDefinition;
import org.springframework.transaction.support.TransactionTemplate;

import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.trustMed.claimService.bean.QuestionnaireOutbox;
import com.trustMed.claimService.dto.AcquiredOutboxEvent;
import com.trustMed.claimService.enums.OutboxStatus;
import com.trustMed.claimService.enums.QuestionnaireType;
import com.trustMed.claimService.repository.QuestionnaireOutboxRepository;
import com.trustMed.claimService.service.impl.QuestionnaireOutboxTransactionService;

@ActiveProfiles("e2e")
@SpringBootTest(properties = {
    "spring.datasource.url=jdbc:mysql://127.0.0.1:3308/trustmed_outbox_it",
    "spring.datasource.username=outbox_tester",
    "spring.datasource.password=${TRUSTMED_OUTBOX_IT_PASSWORD}",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.jpa.open-in-view=false",
    "spring.sql.init.mode=never",
    "spring.flyway.enabled=false",
    "spring.liquibase.enabled=false",
    "eureka.client.enabled=false",
    "spring.cloud.config.enabled=false"
})
class QuestionnaireOutboxTransactionIntegrationTest {

    @Autowired
    private QuestionnaireOutboxRepository repository;

    @Autowired
    private QuestionnaireOutboxTransactionService service;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlatformTransactionManager transactionManager;


    @BeforeEach
    void setup() {

        // Safety check before deleting test records.
        assertEquals(
                "trustmed_outbox_it",
                jdbcTemplate.queryForObject(
                        "SELECT DATABASE()", String.class));

        repository.deleteAllInBatch();
    }


    // OUTBOX-TC-003
    @Test
    void shouldAcquirePendingEvent() {

        QuestionnaireOutbox event = createPendingEvent();

        AcquiredOutboxEvent acquired =
                service.acquireNextEvent().orElseThrow();

        QuestionnaireOutbox saved = findEvent(event.getEventId());

        assertEquals(event.getEventId(), acquired.eventId());
        assertEquals(OutboxStatus.PROCESSING, saved.getStatus());
        assertNotNull(saved.getLockToken());
        assertEquals(acquired.lockToken(), saved.getLockToken());
        assertTrue(saved.getLockedUntil().isAfter(Instant.now()));
        assertEquals(0, saved.getRetryCount());
    }


    // OUTBOX-TC-004
    @Test
    void shouldCompleteEvent() {

        createPendingEvent();

        AcquiredOutboxEvent acquired =
                service.acquireNextEvent().orElseThrow();

        assertTrue(service.markCompleted(
                acquired.eventId(),
                acquired.lockToken()));

        QuestionnaireOutbox saved = findEvent(acquired.eventId());

        assertEquals(OutboxStatus.COMPLETED, saved.getStatus());
        assertNotNull(saved.getProcessedAt());
        assertNull(saved.getLockToken());
        assertNull(saved.getLockedUntil());
        assertNull(saved.getLastError());
    }


    // OUTBOX-TC-005
    @Test
    void shouldScheduleRetry() {

        createPendingEvent();

        AcquiredOutboxEvent acquired =
                service.acquireNextEvent().orElseThrow();

        Instant before = Instant.now();

        assertTrue(service.markFailure(
                acquired.eventId(),
                acquired.lockToken(),
                "Service unavailable",
                true));

        QuestionnaireOutbox saved = findEvent(acquired.eventId());

        assertEquals(OutboxStatus.PENDING, saved.getStatus());
        assertEquals(1, saved.getRetryCount());
        assertTrue(saved.getNextAttemptAt().isAfter(before));
        assertEquals("Service unavailable", saved.getLastError());
        assertNull(saved.getLockToken());
        assertNull(saved.getLockedUntil());
    }


    // OUTBOX-TC-006
    @Test
    void shouldFailWhenRetriesAreExhausted() {

        QuestionnaireOutbox event = createPendingEvent();

        event.setRetryCount(5);

        repository.saveAndFlush(event);

        AcquiredOutboxEvent acquired =
                service.acquireNextEvent().orElseThrow();

        assertTrue(service.markFailure(
                acquired.eventId(),
                acquired.lockToken(),
                "Service unavailable",
                true));

        QuestionnaireOutbox saved = findEvent(acquired.eventId());

        assertEquals(OutboxStatus.FAILED, saved.getStatus());
        assertEquals(5, saved.getRetryCount());
        assertNull(saved.getLockToken());
        assertNull(saved.getLockedUntil());
    }


    // OUTBOX-TC-007
    @Test
    void shouldRecoverExpiredProcessingEvent() {

        QuestionnaireOutbox event = createPendingEvent();

        String oldToken = UUID.randomUUID().toString();

        event.setStatus(OutboxStatus.PROCESSING);
        event.setLockToken(oldToken);
        event.setLockedUntil(Instant.now().minusSeconds(60));

        repository.saveAndFlush(event);

        AcquiredOutboxEvent acquired =
                service.acquireNextEvent().orElseThrow();

        QuestionnaireOutbox saved = findEvent(acquired.eventId());

        assertEquals(event.getEventId(), acquired.eventId());
        assertEquals(OutboxStatus.PROCESSING, saved.getStatus());
        assertEquals(1, saved.getRetryCount());
        assertNotEquals(oldToken, saved.getLockToken());
        assertTrue(saved.getLockedUntil().isAfter(Instant.now()));
    }


    // OUTBOX-TC-008
    @Test
    void shouldRejectStaleLockToken() {

        createPendingEvent();

        AcquiredOutboxEvent acquired =
                service.acquireNextEvent().orElseThrow();

        boolean updated = service.markCompleted(
                acquired.eventId(),
                UUID.randomUUID().toString());

        assertFalse(updated);

        QuestionnaireOutbox saved = findEvent(acquired.eventId());

        assertEquals(OutboxStatus.PROCESSING, saved.getStatus());
        assertEquals(acquired.lockToken(), saved.getLockToken());
    }


    // OUTBOX-TC-009
    @Test
    void shouldSkipEventLockedByAnotherWorker() {

        QuestionnaireOutbox first = createPendingEvent();
        QuestionnaireOutbox second = createPendingEvent();

        TransactionTemplate transaction =
                new TransactionTemplate(transactionManager);

        transaction.setIsolationLevel(
                TransactionDefinition.ISOLATION_READ_COMMITTED);

        ExecutorService executor =
                Executors.newSingleThreadExecutor();

        try {

            transaction.executeWithoutResult(status -> {

                // Worker A holds a database row lock.
                QuestionnaireOutbox locked =
                        repository.lockNextPendingEvent(
                                Instant.now()).orElseThrow();

                assertEquals(first.getEventId(),
                        locked.getEventId());

                // Worker B must skip Worker A's locked event.
                try {

                    AcquiredOutboxEvent acquired = executor
                            .submit(() ->
                                    service.acquireNextEvent()
                                            .orElseThrow())
                            .get(15, TimeUnit.SECONDS);

                    assertEquals(second.getEventId(),
                            acquired.eventId());

                } catch (InterruptedException e) {

                    Thread.currentThread().interrupt();

                    throw new AssertionError(
                            "Concurrency test interrupted", e);

                } catch (Exception e) {

                    throw new AssertionError(
                            "Concurrent event acquisition failed", e);
                }
            });

        } finally {

            executor.shutdownNow();
        }

        assertEquals(
                OutboxStatus.PENDING,
                findEvent(first.getEventId()).getStatus());

        assertEquals(
                OutboxStatus.PROCESSING,
                findEvent(second.getEventId()).getStatus());
    }


    private QuestionnaireOutbox createPendingEvent() {

        QuestionnaireOutbox event =
                new QuestionnaireOutbox(
                        "CLM-" + UUID.randomUUID(),
                        QuestionnaireType.INSURED);

        event.setNextAttemptAt(Instant.now().minusSeconds(60));

        return repository.saveAndFlush(event);
    }


    private QuestionnaireOutbox findEvent(Long eventId) {

        return repository.findById(eventId).orElseThrow();
    }
}