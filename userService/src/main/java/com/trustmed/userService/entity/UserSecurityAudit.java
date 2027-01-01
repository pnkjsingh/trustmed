
package com.trustmed.userService.entity;

import java.time.Instant;

import com.trustmed.userService.enums.SecurityAuditEventType;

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
	name = "user_security_audit",
	indexes = {
		@Index(
			name = "idx_security_audit_user_time",
			columnList = "user_name, occurred_at"
		),
		@Index(
			name = "idx_security_audit_event_time",
			columnList = "event_type, occurred_at"
		)
	}
)
public class UserSecurityAudit {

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

	@Column(
		name = "actor_user_name",
		nullable = false,
		length = 50,
		updatable = false
	)
	private String actorUserName;

	@Enumerated(EnumType.STRING)
	@Column(
		name = "event_type",
		nullable = false,
		length = 40,
		updatable = false
	)
	private SecurityAuditEventType eventType;

	@Column(
		name = "occurred_at",
		nullable = false,
		updatable = false
	)
	private Instant occurredAt;

	public UserSecurityAudit(
			String userName,
			String actorUserName,
			SecurityAuditEventType eventType,
			Instant occurredAt) {

		this.userName = userName;
		this.actorUserName = actorUserName;
		this.eventType = eventType;
		this.occurredAt = occurredAt;
	}
}
