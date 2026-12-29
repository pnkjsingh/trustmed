package com.trustMed.claimService.service.impl;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.trustMed.claimService.bean.QuestionnaireOutbox;
import com.trustMed.claimService.dto.AcquiredOutboxEvent;
import com.trustMed.claimService.enums.OutboxStatus;
import com.trustMed.claimService.repository.QuestionnaireOutboxRepository;

@Service
public class QuestionnaireOutboxTransactionService {

	private static final int MAX_RETRIES = 5;
	private static final long LOCK_DURATION_SECONDS = 120;
	private static final long INITIAL_RETRY_DELAY_SECONDS = 10;
	private final QuestionnaireOutboxRepository outboxRepository;

	public QuestionnaireOutboxTransactionService(
			QuestionnaireOutboxRepository outboxRepository) {

		this.outboxRepository = outboxRepository;
	}

	// 1. Acquire an event for processing.
	@Transactional(
			propagation = Propagation.REQUIRES_NEW,
			isolation = Isolation.READ_COMMITTED)
	public Optional<AcquiredOutboxEvent> acquireNextEvent() {

		Instant now = Instant.now();

		// Prioritize abandoned processing events.
		Optional<QuestionnaireOutbox> expiredEvent =
				outboxRepository.lockNextExpiredEvent(now);

		if (expiredEvent.isPresent()) {

			QuestionnaireOutbox event = expiredEvent.get();

			if (event.getRetryCount() >= MAX_RETRIES) {

				markTerminalFailure(
						event,
						"Processing lease expired; retries exhausted");

				return Optional.empty();
			}

			event.setRetryCount(event.getRetryCount() + 1);
			event.setLastError("Previous processing lease expired");

			return Optional.of(acquire(event));
		}

		// Otherwise, acquire the next pending event.
		return outboxRepository.lockNextPendingEvent(now)
				.map(this::acquire);
	}


	// 2. Assign a new processing lease.
	private AcquiredOutboxEvent acquire(
			QuestionnaireOutbox event) {

		String lockToken = UUID.randomUUID().toString();

		event.setStatus(OutboxStatus.PROCESSING);
		event.setLockToken(lockToken);

		event.setLockedUntil(
				Instant.now().plusSeconds(LOCK_DURATION_SECONDS));

		return new AcquiredOutboxEvent(
				event.getEventId(),
				event.getClaimNumber(),
				event.getQuestionnaireType(),
				lockToken,
				event.getRetryCount()
		);
    }


	// 3. Mark successful processing.
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public boolean markCompleted(
			Long eventId,
			String lockToken) {

		Optional<QuestionnaireOutbox> result =
				outboxRepository.lockOwnedEvent(
						eventId, lockToken);

		if (result.isEmpty()) {
			return false;
		}

		QuestionnaireOutbox event = result.get();

		event.setStatus(OutboxStatus.COMPLETED);
		event.setProcessedAt(Instant.now());
		event.setLastError(null);

		clearLock(event);

		return true;
	}

	// 4. Schedule retry or mark terminal failure.
	@Transactional(propagation = Propagation.REQUIRES_NEW)
	public boolean markFailure(
			Long eventId,
			String lockToken,
			String errorMessage,
			boolean retryable) {

		Optional<QuestionnaireOutbox> result =
				outboxRepository.lockOwnedEvent(
						eventId, lockToken);

		if (result.isEmpty()) {
			return false;
		}

		QuestionnaireOutbox event = result.get();

		if (!retryable ||
				event.getRetryCount() >= MAX_RETRIES) {

			markTerminalFailure(event, errorMessage);

			return true;
		}

		int retryCount = event.getRetryCount() + 1;

		event.setRetryCount(retryCount);
		event.setStatus(OutboxStatus.PENDING);
		event.setLastError(truncateError(errorMessage));

		long delay = calculateRetryDelay(retryCount);

		event.setNextAttemptAt(
				Instant.now().plusSeconds(delay));

		clearLock(event);

		return true;
	}

    // 5. Mark permanent failure.
	private void markTerminalFailure(
			QuestionnaireOutbox event,
			String errorMessage) {

		event.setStatus(OutboxStatus.FAILED);
		event.setLastError(truncateError(errorMessage));

		clearLock(event);
	}

	// 6. Exponential backoff.
	private long calculateRetryDelay(int retryCount) {

		return INITIAL_RETRY_DELAY_SECONDS
				* (1L << (retryCount - 1));
	}

	// 7. Release processing lease.
	private void clearLock(QuestionnaireOutbox event) {

		event.setLockToken(null);
		event.setLockedUntil(null);
	}

	// 8. Respect database column length.
	private String truncateError(String errorMessage) {

		if (errorMessage == null ||
				errorMessage.isBlank()) {

			return "Unknown processing error";
		}

		return errorMessage.length() > 1000
				? errorMessage.substring(0, 1000)
				: errorMessage;
	}
}