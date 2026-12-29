package com.trustMed.claimService.integration.unit;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.trustMed.claimService.dto.AcquiredOutboxEvent;
import com.trustMed.claimService.dto.OutboxDispatchResult;
import com.trustMed.claimService.enums.QuestionnaireType;
import com.trustMed.claimService.service.impl.QuestionnaireOutboxDispatcher;
import com.trustMed.claimService.service.impl.QuestionnaireOutboxProcessor;
import com.trustMed.claimService.service.impl.QuestionnaireOutboxTransactionService;

@ExtendWith(MockitoExtension.class)
class QuestionnaireOutboxProcessorTest {

    private static final Long EVENT_ID = 1L;

    private static final String LOCK_TOKEN = "test-lock-token";

    private static final AcquiredOutboxEvent EVENT =
            new AcquiredOutboxEvent(
                    EVENT_ID,
                    "CLM98993",
                    QuestionnaireType.INSURED,
                    LOCK_TOKEN,
                    0
            );


    @Mock
    private QuestionnaireOutboxTransactionService
            transactionService;

    @Mock
    private QuestionnaireOutboxDispatcher dispatcher;

    @InjectMocks
    private QuestionnaireOutboxProcessor processor;


    // 1. No available event.
    @Test
    void shouldStopWhenNoEventIsAvailable() {

        when(transactionService.acquireNextEvent())
                .thenReturn(Optional.empty());

        assertFalse(processor.processNextEvent());

        verifyNoInteractions(dispatcher);

        verify(transactionService, never())
                .markCompleted(anyLong(), anyString());

        verify(transactionService, never())
                .markFailure(
                        anyLong(), anyString(),
                        anyString(), anyBoolean());
    }


    // 2. Successful processing.
    @Test
    void shouldMarkSuccessfulEventCompleted() {

        mockAcquiredEvent();

        when(dispatcher.dispatch(EVENT))
                .thenReturn(OutboxDispatchResult.success());

        when(transactionService.markCompleted(
                EVENT_ID, LOCK_TOKEN))
                .thenReturn(true);

        assertTrue(processor.processNextEvent());

        verify(transactionService)
                .markCompleted(EVENT_ID, LOCK_TOKEN);

        verify(transactionService, never())
                .markFailure(
                        anyLong(), anyString(),
                        anyString(), anyBoolean());
    }


    // 3. Retryable failure.
    @Test
    void shouldRecordRetryableFailure() {

        mockAcquiredEvent();

        when(dispatcher.dispatch(EVENT))
                .thenReturn(OutboxDispatchResult.failure(
                        true, "Service unavailable"));

        when(transactionService.markFailure(
                EVENT_ID, LOCK_TOKEN,
                "Service unavailable", true))
                .thenReturn(true);

        assertTrue(processor.processNextEvent());

        verify(transactionService)
                .markFailure(
                        EVENT_ID, LOCK_TOKEN,
                        "Service unavailable", true);
    }


    // 4. Permanent failure.
    @Test
    void shouldRecordPermanentFailure() {

        mockAcquiredEvent();

        when(dispatcher.dispatch(EVENT))
                .thenReturn(OutboxDispatchResult.failure(
                        false, "Invalid request"));

        when(transactionService.markFailure(
                EVENT_ID, LOCK_TOKEN,
                "Invalid request", false))
                .thenReturn(true);

        assertTrue(processor.processNextEvent());

        verify(transactionService)
                .markFailure(
                        EVENT_ID, LOCK_TOKEN,
                        "Invalid request", false);
    }


    // 5. Unexpected dispatcher failure.
    @Test
    void shouldHandleUnexpectedDispatcherException() {

        mockAcquiredEvent();

        when(dispatcher.dispatch(EVENT))
                .thenThrow(new IllegalStateException(
                        "Internal technical error"));

        when(transactionService.markFailure(
                EVENT_ID, LOCK_TOKEN,
                "Unexpected dispatcher failure", true))
                .thenReturn(true);

        assertTrue(processor.processNextEvent());

        verify(transactionService)
                .markFailure(
                        EVENT_ID, LOCK_TOKEN,
                        "Unexpected dispatcher failure", true);
    }


    // 6. Lost event ownership.
    @Test
    void shouldHandleLostEventOwnership() {

        mockAcquiredEvent();

        when(dispatcher.dispatch(EVENT))
                .thenReturn(OutboxDispatchResult.success());

        when(transactionService.markCompleted(
                EVENT_ID, LOCK_TOKEN))
                .thenReturn(false);

        assertTrue(processor.processNextEvent());

        verify(transactionService)
                .markCompleted(EVENT_ID, LOCK_TOKEN);

        verify(transactionService, never())
                .markFailure(
                        anyLong(), anyString(),
                        anyString(), anyBoolean());
    }


    // 7. Database failure during completion.
    @Test
    void shouldPropagateDatabaseUpdateFailure() {

        mockAcquiredEvent();

        when(dispatcher.dispatch(EVENT))
                .thenReturn(OutboxDispatchResult.success());

        when(transactionService.markCompleted(
                EVENT_ID, LOCK_TOKEN))
                .thenThrow(new IllegalStateException(
                        "Database update failed"));

        assertThrows(
                IllegalStateException.class,
                () -> processor.processNextEvent());

        verify(transactionService, never())
                .markFailure(
                        anyLong(), anyString(),
                        anyString(), anyBoolean());
    }


    private void mockAcquiredEvent() {

        when(transactionService.acquireNextEvent())
                .thenReturn(Optional.of(EVENT));
    }
}