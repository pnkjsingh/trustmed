
package com.trustmed.userService.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.dao.PersistenceExceptionTranslationAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.support.TransactionTemplate;

import com.trustmed.userService.config.PasswordEncoderConfig;
import com.trustmed.userService.dto.CreateUserRequest;
import com.trustmed.userService.dto.UpdateUserRequest;
import com.trustmed.userService.entity.User;
import com.trustmed.userService.entity.UserStatusAudit;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.enums.Role;
import com.trustmed.userService.exception.BadRequestException;
import com.trustmed.userService.repository.UserInsertRepository;
import com.trustmed.userService.repository.UserRepository;
import com.trustmed.userService.repository.UserStatusAuditRepository;
import com.trustmed.userService.service.impl.UserAccountLifecycleService;
import com.trustmed.userService.service.impl.UserServiceImpl;

import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;

@DataJpaTest(showSql = false)

@ImportAutoConfiguration(
    PersistenceExceptionTranslationAutoConfiguration.class
)

@ActiveProfiles("user-it")

@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)

@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:mysql://127.0.0.1:3307/trustmed_user_it",
    "spring.datasource.username=trustmed_user_tester",
    "spring.datasource.password=${TRUSTMED_USER_IT_PASSWORD}",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.cloud.config.enabled=false",
    "spring.cloud.discovery.enabled=false",
    "eureka.client.enabled=false",
    "spring.sql.init.mode=never"
})

@Import({
    UserAccountLifecycleService.class,
    UserServiceImpl.class,
    UserInsertRepository.class,
    PasswordEncoderConfig.class
})

@Transactional(propagation = Propagation.NOT_SUPPORTED)

@DirtiesContext(
    classMode = DirtiesContext.ClassMode.AFTER_CLASS
)

class UserAccountLifecycleIntegrationTest {

    @Autowired
    private UserAccountLifecycleService lifecycleService;

    @Autowired
    private UserServiceImpl userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserStatusAuditRepository auditRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @PersistenceContext
    private EntityManager entityManager;

    private static final String ADMIN = "admin01";

    private static final String MANAGER = "manager01";

    private static final String INVESTIGATOR =
            "investigator01";

    @BeforeEach
    void setup() {

        // Verify database isolation before cleanup

        assertThat(jdbcTemplate.queryForObject(
                "SELECT DATABASE()", String.class))
                .isEqualTo("trustmed_user_it");

        assertThat(jdbcTemplate.queryForObject(
                "SELECT CURRENT_USER()", String.class))
                .isEqualTo("trustmed_user_tester@%");

        jdbcTemplate.update(
                "DELETE FROM user_status_audit");

        jdbcTemplate.update(
                "DELETE FROM `user`");

        createUser(
                ADMIN, Role.Admin, Active.Enable);

        createUser(
                MANAGER, Role.Manager, Active.Enable);

        createUser(
                INVESTIGATOR,
                Role.Investigator,
                Active.Enable);
    }

    // TC-UL-IT-001
    @Test
    void shouldPersistDisablementAndAudit() {

        lifecycleService.changeAccountStatus(
                INVESTIGATOR,
                Active.Disable,
                ADMIN,
                "Integration test disablement"
        );

        User target = getUser(INVESTIGATOR);

        assertThat(target.getActive())
                .isEqualTo(Active.Disable);

        assertThat(target.getDisabledAt())
                .isNotNull();

        assertThat(target.getDisabledBy())
                .isEqualTo(ADMIN);

        assertThat(target.getUpdatedAt())
                .isEqualTo(target.getDisabledAt());

        assertThat(userRepository.count())
                .isEqualTo(3);

        List<UserStatusAudit> audits =
                getAuditHistory(INVESTIGATOR);

        assertThat(audits).hasSize(1);

        UserStatusAudit audit = audits.get(0);

        assertThat(audit.getAuditId()).isNotNull();

        assertThat(audit.getPreviousStatus())
                .isEqualTo(Active.Enable);

        assertThat(audit.getNewStatus())
                .isEqualTo(Active.Disable);

        assertThat(audit.getChangedBy())
                .isEqualTo(ADMIN);

        assertThat(audit.getChangedAt())
                .isEqualTo(target.getDisabledAt());

        assertThat(audit.getReason())
                .isEqualTo("Integration test disablement");
    }

    // TC-UL-IT-002
    @Test
    void shouldPreserveHistoryAndHandleRepeatedRequests() {

        lifecycleService.changeAccountStatus(
                INVESTIGATOR,
                Active.Disable,
                ADMIN,
                "First disablement"
        );

        User firstDisabled = getUser(INVESTIGATOR);

        lifecycleService.changeAccountStatus(
                INVESTIGATOR,
                Active.Disable,
                MANAGER,
                "Repeated disablement"
        );

        User repeatedlyDisabled = getUser(INVESTIGATOR);

        assertThat(repeatedlyDisabled.getDisabledAt())
                .isEqualTo(firstDisabled.getDisabledAt());

        assertThat(repeatedlyDisabled.getDisabledBy())
                .isEqualTo(ADMIN);

        assertThat(repeatedlyDisabled.getUpdatedAt())
                .isEqualTo(firstDisabled.getUpdatedAt());

        assertThat(auditRepository.countByUserName(
                INVESTIGATOR))
                .isEqualTo(1);

        lifecycleService.changeAccountStatus(
                INVESTIGATOR,
                Active.Enable,
                MANAGER,
                "Account re-enabled"
        );

        User enabled = getUser(INVESTIGATOR);

        assertThat(enabled.getActive())
                .isEqualTo(Active.Enable);

        assertThat(enabled.getDisabledAt()).isNull();
        assertThat(enabled.getDisabledBy()).isNull();

        lifecycleService.changeAccountStatus(
                INVESTIGATOR,
                Active.Enable,
                ADMIN,
                "Repeated enablement"
        );

        List<UserStatusAudit> audits =
                getAuditHistory(INVESTIGATOR);

        assertThat(audits)
                .hasSize(2)
                .extracting(UserStatusAudit::getNewStatus)
                .containsExactly(
                        Active.Enable,
                        Active.Disable);
    }

    // TC-UL-IT-003
    @Test
    void shouldRejectManagerDisablingAdmin() {

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        ADMIN,
                        Active.Disable,
                        MANAGER,
                        null))
                .isInstanceOf(AccessDeniedException.class);

        assertThat(getUser(ADMIN).getActive())
                .isEqualTo(Active.Enable);

        assertThat(auditRepository.countByUserName(ADMIN))
                .isZero();
    }

    // TC-UL-IT-004
    @Test
    void shouldPreventCaseInsensitiveSelfDisablement() {

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        "ADMIN01",
                        Active.Disable,
                        ADMIN,
                        null))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining(
                        "cannot disable your own account");

        assertThat(getUser(ADMIN).getActive())
                .isEqualTo(Active.Enable);

        assertThat(auditRepository.countByUserName(ADMIN))
                .isZero();
    }

    // TC-UL-IT-005
    @Test
    void shouldRejectDisabledActor() {

        lifecycleService.changeAccountStatus(
                MANAGER,
                Active.Disable,
                ADMIN,
                null
        );

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        INVESTIGATOR,
                        Active.Disable,
                        MANAGER,
                        null))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("disabled");

        assertThat(getUser(INVESTIGATOR).getActive())
                .isEqualTo(Active.Enable);

        assertThat(auditRepository.countByUserName(
                INVESTIGATOR))
                .isZero();
    }

    // TC-UL-IT-006
    @Test
    void shouldPreventReuseOfDisabledAccountIdentity() {

        lifecycleService.changeAccountStatus(
                INVESTIGATOR,
                Active.Disable,
                ADMIN,
                null
        );

        User original = getUser(INVESTIGATOR);

        CreateUserRequest duplicateUsername =
                createRequest(
                        INVESTIGATOR,
                        "new-email@example.com");

        assertThatThrownBy(() ->
                userService.createUser(duplicateUsername))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Username already exists");

        CreateUserRequest duplicateEmail =
                createRequest(
                        "new-investigator",
                        original.getEmail());

        assertThatThrownBy(() ->
                userService.createUser(duplicateEmail))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Email already registered");

        assertThat(userRepository.count())
                .isEqualTo(3);

        assertThat(getUser(INVESTIGATOR).getActive())
                .isEqualTo(Active.Disable);
    }

    // TC-UL-IT-007
    @Test
    void shouldRejectStatusChangeWhenAuditInsertionFails() {

        User original = getUser(INVESTIGATOR);

        jdbcTemplate.execute("""
            ALTER TABLE user_status_audit
            ADD CONSTRAINT chk_lifecycle_test_audit_reason
            CHECK (
                reason IS NULL
                OR reason <> 'FORCE-AUDIT-FAILURE'
            )
            """);

        try {

            assertThatThrownBy(() ->
                    lifecycleService.changeAccountStatus(
                            INVESTIGATOR,
                            Active.Disable,
                            ADMIN,
                            "FORCE-AUDIT-FAILURE"))
                    .isInstanceOf(RuntimeException.class)
                    .hasStackTraceContaining(
                            "chk_lifecycle_test_audit_reason");

            User target = getUser(INVESTIGATOR);

            assertThat(target.getActive())
                    .isEqualTo(Active.Enable);

            assertThat(target.getDisabledAt()).isNull();
            assertThat(target.getDisabledBy()).isNull();

            assertThat(target.getUpdatedAt())
                    .isEqualTo(original.getUpdatedAt());

            assertThat(auditRepository.countByUserName(
                    INVESTIGATOR))
                    .isZero();

        } finally {

            jdbcTemplate.execute("""
                ALTER TABLE user_status_audit
                DROP CHECK chk_lifecycle_test_audit_reason
                """);
        }
    }

    // TC-UL-IT-008
    @Test
    void shouldRollbackStatusAndAuditTogether() {

        TransactionTemplate transaction =
                new TransactionTemplate(transactionManager);

        assertThatThrownBy(() ->
                transaction.executeWithoutResult(status -> {

                    lifecycleService.changeAccountStatus(
                            INVESTIGATOR,
                            Active.Disable,
                            ADMIN,
                            "Transaction rollback test"
                    );

                    entityManager.flush();

                    // Confirm both writes occurred inside
                    // the active transaction

                    String currentStatus =
                            jdbcTemplate.queryForObject(
                                    """
                                    SELECT active
                                    FROM `user`
                                    WHERE user_name = ?
                                    """,
                                    String.class,
                                    INVESTIGATOR);

                    Long auditCount =
                            jdbcTemplate.queryForObject(
                                    """
                                    SELECT COUNT(*)
                                    FROM user_status_audit
                                    WHERE user_name = ?
                                    """,
                                    Long.class,
                                    INVESTIGATOR);

                    assertThat(currentStatus)
                            .isEqualTo("Disable");

                    assertThat(auditCount)
                            .isEqualTo(1L);

                    throw new IllegalStateException(
                            "FORCED-TRANSACTION-ROLLBACK");

                }))
                .isInstanceOf(IllegalStateException.class)
                .hasMessage("FORCED-TRANSACTION-ROLLBACK");

        User target = getUser(INVESTIGATOR);

        assertThat(target.getActive())
                .isEqualTo(Active.Enable);

        assertThat(target.getDisabledAt()).isNull();
        assertThat(target.getDisabledBy()).isNull();

        assertThat(auditRepository.countByUserName(
                INVESTIGATOR))
                .isZero();
    }

    // TC-UL-IT-009
    @Test
    void shouldPreventConcurrentAdminDisablement()
            throws Exception {

        createUser(
                "admin02",
                Role.Admin,
                Active.Enable);

        RuntimeException secondFailure =
                runContendingOperations(

                    () -> lifecycleService.changeAccountStatus(
                            "admin02",
                            Active.Disable,
                            ADMIN,
                            "First administrative operation"),

                    () -> lifecycleService.changeAccountStatus(
                            ADMIN,
                            Active.Disable,
                            "admin02",
                            "Second administrative operation")
                );

        assertThat(secondFailure)
                .isInstanceOf(AccessDeniedException.class);

        assertThat(getUser(ADMIN).getActive())
                .isEqualTo(Active.Enable);

        assertThat(getUser("admin02").getActive())
                .isEqualTo(Active.Disable);

        long enabledAdmins = userRepository
                .findByActive(Active.Enable)
                .stream()
                .filter(user -> user.getRole() == Role.Admin)
                .count();

        assertThat(enabledAdmins).isEqualTo(1);

        assertThat(auditRepository.countByUserName(ADMIN))
                .isZero();

        assertThat(auditRepository.countByUserName("admin02"))
                .isEqualTo(1);
    }

    // TC-UL-IT-010
    @Test
    void shouldPreventProfileUpdateFromOverwritingStatus()
            throws Exception {

        UpdateUserRequest request =
                new UpdateUserRequest();

        request.setFullName("Updated Investigator");

        RuntimeException secondFailure =
                runContendingOperations(

                    () -> lifecycleService.changeAccountStatus(
                            INVESTIGATOR,
                            Active.Disable,
                            ADMIN,
                            "Concurrent profile update test"),

                    () -> userService.updateUser(
                            INVESTIGATOR,
                            request)
                );

        assertThat(secondFailure).isNull();

        User target = getUser(INVESTIGATOR);

        assertThat(target.getActive())
                .isEqualTo(Active.Disable);

        assertThat(target.getFullName())
                .isEqualTo("Updated Investigator");

        assertThat(target.getDisabledAt())
                .isNotNull();

        assertThat(target.getDisabledBy())
                .isEqualTo(ADMIN);

        assertThat(auditRepository.countByUserName(
                INVESTIGATOR))
                .isEqualTo(1);
    }

    // Helper: execute two operations while
    // deliberately retaining the first transaction lock

    private RuntimeException runContendingOperations(
            Runnable firstOperation,
            Runnable secondOperation) throws Exception {

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch firstReady =
                new CountDownLatch(1);

        CountDownLatch releaseFirst =
                new CountDownLatch(1);

        CountDownLatch secondStarted =
                new CountDownLatch(1);

        TransactionTemplate transaction =
                new TransactionTemplate(transactionManager);

        try {

            Future<?> first = executor.submit(() -> {

                transaction.executeWithoutResult(status -> {

                    firstOperation.run();

                    firstReady.countDown();

                    awaitLatch(releaseFirst);
                });
            });

            assertThat(firstReady.await(
                    60, TimeUnit.SECONDS))
                    .as("First transaction acquired locks")
                    .isTrue();

            Future<RuntimeException> second =
                    executor.submit(() -> {

                        secondStarted.countDown();

                        try {

                            secondOperation.run();

                            return null;

                        } catch (RuntimeException ex) {

                            return ex;
                        }
                    });

            assertThat(secondStarted.await(
                    30, TimeUnit.SECONDS))
                    .isTrue();

            // Second operation should not complete
            // while the first transaction holds its locks

            assertThatThrownBy(() ->
                    second.get(1, TimeUnit.SECONDS))
                    .isInstanceOf(TimeoutException.class);

            releaseFirst.countDown();

            first.get(90, TimeUnit.SECONDS);

            return second.get(90, TimeUnit.SECONDS);

        } finally {

            releaseFirst.countDown();

            executor.shutdownNow();

            assertThat(executor.awaitTermination(
                    30, TimeUnit.SECONDS))
                    .isTrue();
        }
    }

    private void awaitLatch(CountDownLatch latch) {

        try {

            if (!latch.await(60, TimeUnit.SECONDS)) {

                throw new IllegalStateException(
                        "Timed out waiting for transaction");
            }

        } catch (InterruptedException ex) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Transaction execution interrupted",
                    ex);
        }
    }

    private User createUser(
            String username,
            Role role,
            Active active) {

        User user = new User();

        user.setUserName(username);
        user.setEmail(username + "@example.com");
        user.setPassword("TEST_PASSWORD_HASH");
        user.setFullName(username);
        user.setPhoneNumber("9876543210");
        user.setRole(role);
        user.setActive(active);
        user.setCreatedAt(Instant.now());
        user.setUpdatedAt(Instant.now());

        return userRepository.saveAndFlush(user);
    }

    private CreateUserRequest createRequest(
            String username,
            String email) {

        CreateUserRequest request =
                new CreateUserRequest();

        request.setUserName(username);
        request.setEmail(email);
        request.setPassword("TestPassword123");
        request.setFullName("Test Investigator");
        request.setPhoneNumber("9876543210");
        request.setRole(Role.Investigator);
        request.setActive(Active.Enable);

        return request;
    }

    private User getUser(String username) {

        return userRepository.findById(username)
                .orElseThrow();
    }

    private List<UserStatusAudit> getAuditHistory(
            String username) {

        return auditRepository
                .findByUserNameOrderByChangedAtDescAuditIdDesc(
                        username);
    }
}
