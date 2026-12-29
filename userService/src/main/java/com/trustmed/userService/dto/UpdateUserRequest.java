package com.trustmed.userService.dto;

import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class UpdateUserRequest {

	@Size(max = 100, message = "Full name cannot exceed 100 characters")
	private String fullName;

	@Size(max = 15, message = "Phone number cannot exceed 15 characters")
	private String phoneNumber;
}