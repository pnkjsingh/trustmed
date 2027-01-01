
package com.trustmed.userService.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;

import com.trustmed.userService.validation.PasswordPolicy;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.NotBlank;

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
	private String newPassword;

	@JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
	@NotBlank(message = "Confirmation password is required")
	private String confirmPassword;

	@JsonIgnore
	@AssertTrue(
		message = "Current password exceeds BCrypt input limits"
	)
	public boolean isCurrentPasswordLengthValid() {

		return currentPassword == null
				|| PasswordPolicy.fitsBcryptLimit(currentPassword);
    }

    @JsonIgnore
    @AssertTrue(
        message = "New password must contain at least 15 characters"
    )
    public boolean isNewPasswordMinimumLengthValid() {

        return newPassword == null

                || PasswordPolicy.hasMinimumLength(
                        newPassword);
    }


    @JsonIgnore
    @AssertTrue(
        message = "New password must be valid UTF-8 and cannot exceed 72 bytes"
    )
    public boolean isNewPasswordLengthValid() {

        return newPassword == null

                || PasswordPolicy.fitsBcryptLimit(
                        newPassword);
    }


    @JsonIgnore
    @AssertTrue(
        message = "New password and confirmation password must match"
    )
    public boolean isConfirmationMatching() {

        if (newPassword == null
                || confirmPassword == null) {

            return true;
        }

        return newPassword.equals(confirmPassword);
    }
}
