
package com.trustmed.userService.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import com.trustmed.userService.enums.Active;
import com.trustmed.userService.enums.Role;
import com.trustmed.userService.validation.PasswordPolicy;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CreateUserRequest {

	@NotBlank(message = "Username is required")
	@Size(
		max = 50,
		message = "Username cannot exceed 50 characters"
	)
	private String userName;

	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	@NotBlank(message = "Password is required")
	private String password;

	@NotBlank(message = "Email is required")
	@Email(message = "Please enter a valid email address")
	@Size(max = 100)
	private String email;

	@Size(max = 100)
	private String fullName;

	@Size(max = 15)
	private String phoneNumber;

	@NotNull(message = "Role is required")
	private Role role;

	@NotNull(message = "Account status is required")
	private Active active;

	@JsonIgnore
	@AssertTrue(
		message = "Password must contain at least 15 characters"
	)
	public boolean isPasswordMinimumLengthValid() {
		return password == null
				|| PasswordPolicy.hasMinimumLength(
						password);
	}

	@JsonIgnore
	@AssertTrue(
		message = "Password must be valid UTF-8 and cannot exceed 72 bytes"
	)
	public boolean isPasswordLengthValid() {
		return password == null
				|| PasswordPolicy.fitsBcryptLimit(
						password);
	}
}
