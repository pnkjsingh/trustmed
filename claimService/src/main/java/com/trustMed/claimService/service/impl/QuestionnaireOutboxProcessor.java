package com.trustMed.claimService.service.impl;

import java.util.Optional;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.trustMed.claimService.dto.AcquiredOutboxEvent;
import com.trustMed.claimService.dto.OutboxDispatchResult;

@Service
public class QuestionnaireOutboxProcessor {

    private static final Logger LOGGER =
            LoggerFactory.getLogger(
                    QuestionnaireOutboxProcessor.class);

    private final QuestionnaireOutboxTransactionService
            transactionService;

    private final QuestionnaireOutboxDispatcher dispatcher;


    public QuestionnaireOutboxProcessor(
            QuestionnaireOutboxTransactionService transactionService,
            QuestionnaireOutboxDispatcher dispatcher) {

        this.transactionService = transactionService;
        this.dispatcher = dispatcher;
    }


    @Transactional(propagation = Propagation.NEVER)
    public boolean processNextEvent() {

        // Step 1: Acquire and commit event ownership.

        Optional<AcquiredOutboxEvent> optionalEvent =
                transactionService.acquireNextEvent();

        if (optionalEvent.isEmpty()) {

            return false;
        }

        AcquiredOutboxEvent event = optionalEvent.get();

        OutboxDispatchResult result;


        // Step 2: Execute remote API outside transaction.

        try {

            result = dispatcher.dispatch(event);

        } catch (RuntimeException exception) {

            LOGGER.error(
                    "Unexpected dispatcher failure. Event ID: {}, Type: {}",
                    event.eventId(),
                    exception.getClass().getSimpleName());

            result = OutboxDispatchResult.failure(
                    true,
                    "Unexpected dispatcher failure");
        }


        // Step 3: Store processing result.

        boolean updated;

        if (result.successful()) {

            updated = transactionService.markCompleted(
                    event.eventId(),
                    event.lockToken());

            if (updated) {

                LOGGER.info(
                        "Outbox event completed. Event ID: {}, Type: {}",
                        event.eventId(),
                        event.questionnaireType());
            }

        } else {

            updated = transactionService.markFailure(
                    event.eventId(),
                    event.lockToken(),
                    result.errorMessage(),
                    result.retryable());

            if (updated) {

                LOGGER.warn(
                        "Outbox failure recorded. Event ID: {}, Retryable: {}",
                        event.eventId(),
                        result.retryable());
            }
        }


        // Step 4: Handle lost event ownership.

        if (!updated) {

            LOGGER.warn(
                    "Outbox update rejected due to lost ownership. Event ID: {}",
                    event.eventId());
        }

        return true;
    }
}