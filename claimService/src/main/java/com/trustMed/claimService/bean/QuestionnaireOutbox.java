package com.trustMed.claimService.bean;

import java.time.Instant;

import com.trustMed.claimService.enums.OutboxStatus;
import com.trustMed.claimService.enums.QuestionnaireType;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(
	name = "questionnaire_outbox",
	uniqueConstraints = {
		@UniqueConstraint(
			name = "uk_outbox_claim_questionnaire",
			columnNames = {"claim_number", "questionnaire_type"}
		)
	},
	indexes = {
		@Index(
			name = "idx_outbox_status_next_attempt",
			columnList = "status, next_attempt_at"
		),
		@Index(
			name = "idx_outbox_claim_number",
			columnList = "claim_number"
		),
		@Index(
			name = "idx_outbox_status_locked_until",
			columnList = "status, locked_until"
		)
	}
)
@Getter
@Setter
@NoArgsConstructor
public class QuestionnaireOutbox {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "event_id")
	private Long eventId;

	@Column(name = "claim_number", nullable = false)
	private String claimNumber;

	@Enumerated(EnumType.STRING)
	@Column(name = "questionnaire_type", nullable = false)
	private QuestionnaireType questionnaireType;

	@Enumerated(EnumType.STRING)
	@Column(name = "status", nullable = false)
	private OutboxStatus status = OutboxStatus.PENDING;

	@Column(name = "retry_count", nullable = false)
	private int retryCount = 0;

	@Column(name = "created_at", nullable = false)
	private Instant createdAt;

	@Column(name = "next_attempt_at", nullable = false)
	private Instant nextAttemptAt;

	@Column(name = "processed_at")
	private Instant processedAt;

	@Column(name = "last_error", length = 1000)
	private String lastError;

	@Column(name = "locked_until")
	private Instant lockedUntil;

	@Column(name = "lock_token", length = 36)
	private String lockToken;

	public QuestionnaireOutbox(String claimNumber, QuestionnaireType questionnaireType) {

		this.claimNumber = claimNumber;
		this.questionnaireType = questionnaireType;
		this.status = OutboxStatus.PENDING;
		this.retryCount = 0;
		this.createdAt = Instant.now();
		this.nextAttemptAt = this.createdAt;
	}
}