package com.trustMed.claimService.repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.trustMed.claimService.bean.QuestionnaireOutbox;

@Repository
public interface QuestionnaireOutboxRepository extends JpaRepository<QuestionnaireOutbox, Long> {

	// 1. Lock the next eligible pending event.
	@Transactional(propagation = Propagation.MANDATORY)
	@Query(value = """
			SELECT *
			FROM questionnaire_outbox
			WHERE status = 'PENDING'
			  AND next_attempt_at <= :now
			ORDER BY next_attempt_at ASC, event_id ASC
			LIMIT 1
			FOR UPDATE SKIP LOCKED
			""", nativeQuery = true)
	Optional<QuestionnaireOutbox> lockNextPendingEvent(
			@Param("now") Instant now);


	// 2. Lock an expired processing event for recovery.
	@Transactional(propagation = Propagation.MANDATORY)
	@Query(value = """
			SELECT *
			FROM questionnaire_outbox
			WHERE status = 'PROCESSING'
				AND locked_until <= :now
			ORDER BY locked_until ASC, event_id ASC
			LIMIT 1
			FOR UPDATE SKIP LOCKED
			""", nativeQuery = true)
	Optional<QuestionnaireOutbox> lockNextExpiredEvent(
			@Param("now") Instant now);


	// 3. Lock an event only if the worker still owns it.
	@Transactional(propagation = Propagation.MANDATORY)
	@Query(value = """
			SELECT *
			FROM questionnaire_outbox
			WHERE event_id = :eventId
				AND status = 'PROCESSING'
				AND lock_token = :lockToken
			FOR UPDATE
			""", nativeQuery = true)
	Optional<QuestionnaireOutbox> lockOwnedEvent(
		@Param("eventId") Long eventId,
		@Param("lockToken") String lockToken);

	// Coordinate deletion with the existing outbox worker's database locks.
	@Transactional(propagation = Propagation.MANDATORY)
	@Query(value = """
	        SELECT *
	        FROM questionnaire_outbox
	        WHERE claim_number = :claimNumber
	        ORDER BY event_id
	        FOR UPDATE
	        """, nativeQuery = true)
	List<QuestionnaireOutbox> lockEventsByClaimNumber(
	        @Param("claimNumber") String claimNumber);
}