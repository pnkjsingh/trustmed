
package com.trustmed.userService.entity;

import java.time.Instant;

import com.trustmed.userService.enums.Active;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Table(
	name = "user_status_audit",
	indexes = {
		@Index(
			name = "idx_user_status_audit_user",
			columnList = "user_name, changed_at"
		),
		@Index(
			name = "idx_user_status_audit_actor",
			columnList = "changed_by, changed_at"
		)
	}
)
public class UserStatusAudit {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	@Column(name = "audit_id")
	private Long auditId;

	@Column(
		name = "user_name",
		nullable = false,
		length = 50,
		updatable = false
	)
	private String userName;

	@Enumerated(EnumType.STRING)
	@Column(
		name = "previous_status",
		nullable = false,
		length = 20,
		updatable = false
	)
	private Active previousStatus;

	@Enumerated(EnumType.STRING)
	@Column(
		name = "new_status",
		nullable = false,
		length = 20,
		updatable = false
	)
	private Active newStatus;

	@Column(
		name = "changed_by",
		nullable = false,
		length = 50,
		updatable = false
	)
	private String changedBy;

	@Column(
		name = "changed_at",
		nullable = false,
		updatable = false
	)
	private Instant changedAt;

	@Column(
		name = "reason",
		length = 500,
		updatable = false
	)
	private String reason;

	public UserStatusAudit(
			String userName,
			Active previousStatus,
			Active newStatus,
			String changedBy,
			Instant changedAt,
			String reason) {

		this.userName = userName;
		this.previousStatus = previousStatus;
		this.newStatus = newStatus;
		this.changedBy = changedBy;
		this.changedAt = changedAt;
		this.reason = reason;
	}
}
