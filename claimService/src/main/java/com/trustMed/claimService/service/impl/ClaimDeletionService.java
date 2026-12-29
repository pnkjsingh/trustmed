package com.trustMed.claimService.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trustMed.claimService.bean.Claim;
import com.trustMed.claimService.bean.QuestionnaireOutbox;
import com.trustMed.claimService.enums.OutboxStatus;
import com.trustMed.claimService.exception.ClaimDeletionConflictException;
import com.trustMed.claimService.exception.NotFoundException;
import com.trustMed.claimService.repository.ClaimRepository;
import com.trustMed.claimService.repository.QuestionnaireOutboxRepository;

@Service
public class ClaimDeletionService {

	private final ClaimRepository claimRepository;

	private final QuestionnaireOutboxRepository outboxRepository;

	public ClaimDeletionService(
			ClaimRepository claimRepository,
			QuestionnaireOutboxRepository outboxRepository) {

		this.claimRepository = claimRepository;
		this.outboxRepository = outboxRepository;
	}

	@Transactional
	public void deleteClaim(String claimNumber, String deletedBy) {

		if (deletedBy == null || deletedBy.isBlank()
				|| deletedBy.length() > 255) {
			throw new IllegalArgumentException(
					"Valid deletion identity is required");
		}

		// 1. Lock the claim
		Claim claim = claimRepository
				.lockClaimForDeletion(claimNumber)
				.orElseThrow(() -> new NotFoundException(
						"Claim not found with claim number: "
							+ claimNumber));

		// 2. Idempotent deletion
		if (claim.isDeleted()) {
			return;
		}

		// 3. Lock all associated outbox events
		List<QuestionnaireOutbox> events =
				outboxRepository.lockEventsByClaimNumber(
						claimNumber);

		// 4. Reject deletion during processing
		boolean processing = events.stream()
				.anyMatch(event ->
					event.getStatus()
						== OutboxStatus.PROCESSING);

		if (processing) {
            throw new ClaimDeletionConflictException(
		"Claim questionnaire processing is in progress. "
			+ "Please retry deletion later.");
		}

		Instant now = Instant.now();

		// 5. Cancel pending and failed events
		for (QuestionnaireOutbox event : events) {

			if (event.getStatus() == OutboxStatus.PENDING
					|| event.getStatus() == OutboxStatus.FAILED) {

				event.setStatus(OutboxStatus.CANCELLED);
				event.setProcessedAt(now);
				event.setLockToken(null);
				event.setLockedUntil(null);
			}
		}

		// 6. Soft delete the claim
		claim.setDeleted(true);
		claim.setDeletedAt(now);
		claim.setDeletedBy(deletedBy);

		// JPA dirty checking persists all changes
		// within the same transaction.
	}
}