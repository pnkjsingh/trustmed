package com.trustmed.userService.dto;

import java.time.Instant;

import com.trustmed.userService.enums.Active;
import com.trustmed.userService.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class UserResponse {

	private final String userName;

	private final String email;

	private final String fullName;

	private final String phoneNumber;

	private final Role role;

	private final Active active;

	private final Instant createdAt;

	private final Instant updatedAt;

	private final Instant lastLogin;
}