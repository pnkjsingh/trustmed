package com.trustmed.userService.dto;

import java.nio.charset.StandardCharsets;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChangePasswordRequest {

	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	@NotBlank(message = "Current password is required")
	private String currentPassword;

	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	@NotBlank(message = "New password is required")
	@Size(min = 12, message = "New password must contain at least 12 characters")
	private String newPassword;

	@JsonIgnore
	@AssertTrue(message = "New password cannot exceed 72 UTF-8 bytes")
	public boolean isNewPasswordLengthValid() {

		return newPassword == null ||
				newPassword.getBytes(StandardCharsets.UTF_8).length <= 72;
	}
}