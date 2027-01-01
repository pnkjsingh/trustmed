package com.trustmed.userService.unit;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import com.trustmed.userService.dto.CreateUserRequest;
import com.trustmed.userService.dto.UpdateUserRequest;
import com.trustmed.userService.dto.ChangePasswordRequest;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.enums.Role;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import jakarta.validation.ValidatorFactory;

class UserRequestValidationTest {

    private static ValidatorFactory factory;

    private static Validator validator;

    @BeforeAll
    static void setup() {

        factory = Validation.buildDefaultValidatorFactory();

        validator = factory.getValidator();
    }

    @AfterAll
    static void cleanup() {

        factory.close();
    }

    // TC-DTO-001
    @Test
    void shouldAcceptValidCreateUserRequest() {

        CreateUserRequest request = createValidRequest();

        assertThat(validator.validate(request))
            .isEmpty();
    }

    // TC-DTO-002
    @Test
    void shouldRejectBlankUsername() {

        CreateUserRequest request = createValidRequest();

        request.setUserName(" ");

        assertThat(validator.validate(request))
            .extracting(v -> v.getPropertyPath().toString())
            .contains("userName");
    }

    // TC-DTO-003
    @Test
    void shouldRejectInvalidEmail() {

        CreateUserRequest request = createValidRequest();
        request.setEmail("invalid-email");
        assertThat(validator.validate(request))
            .extracting(v -> v.getPropertyPath().toString())
            .contains("email");
    }

    // TC-DTO-004
    @Test
    void shouldRejectShortPassword() {

        CreateUserRequest request = createValidRequest();

        request.setPassword("Short123");

        assertThat(validator.validate(request))
            .extracting(v -> v.getPropertyPath().toString())
            .contains("passwordMinimumLengthValid");
    }

    // TC-DTO-005
    @Test
    void shouldRejectPasswordExceeding72Utf8Bytes() {

        CreateUserRequest request = createValidRequest();

        request.setPassword("\u00E9".repeat(37));

        assertThat(validator.validate(request))
            .extracting(v -> v.getPropertyPath().toString())
            .contains("passwordLengthValid");
    }

    // TC-DTO-006
    @Test
    void shouldRejectMissingRoleAndAccountStatus() {

        CreateUserRequest request = createValidRequest();
        request.setRole(null);
        request.setActive(null);

        assertThat(validator.validate(request))
            .extracting(v -> v.getPropertyPath().toString())
            .contains("role", "active");
    }

    // TC-DTO-007
    @Test
    void shouldRejectOversizedProfileFields() {

        UpdateUserRequest request = new UpdateUserRequest();

        request.setFullName("A".repeat(101));
        request.setPhoneNumber("9".repeat(16));

        assertThat(validator.validate(request))
            .extracting(v -> v.getPropertyPath().toString())
            .contains("fullName", "phoneNumber");
    }

    // TC-DTO-008
    @Test
    void shouldRejectInvalidChangePasswordRequest() {

        ChangePasswordRequest request =
                new ChangePasswordRequest();

        request.setCurrentPassword("");
        request.setNewPassword("short");
        request.setConfirmPassword("short");

        assertThat(validator.validate(request))
            .extracting(v -> v.getPropertyPath().toString())
            .contains(
                    "currentPassword",
                    "newPasswordMinimumLengthValid"
            );
    }

    // TC-DTO-009
    @Test
    void shouldAcceptValidChangePasswordRequest() {

        ChangePasswordRequest request =
                new ChangePasswordRequest();

        request.setCurrentPassword("OldPassword123");
        request.setNewPassword("NewPassword1234");
        request.setConfirmPassword("NewPassword1234");

        assertThat(validator.validate(request))
            .isEmpty();
    }

    // TC-DTO-010
    @Test
    void shouldRejectCreationPasswordOf14Characters() {

        CreateUserRequest request = createValidRequest();

        request.setPassword("A".repeat(14));

        assertThat(validator.validate(request))
            .extracting(v -> v.getPropertyPath().toString())
            .contains("passwordMinimumLengthValid");
    }

    // TC-DTO-011
    @Test
    void shouldAcceptCreationPasswordOf15Characters() {

        CreateUserRequest request = createValidRequest();

        request.setPassword("A".repeat(15));

        assertThat(validator.validate(request))
            .isEmpty();
    }

    // TC-DTO-012
    @Test
    void shouldRejectNewPasswordOf14Characters() {

        ChangePasswordRequest request =
            createValidPasswordChangeRequest();

        request.setNewPassword("A".repeat(14));
        request.setConfirmPassword("A".repeat(14));

        assertThat(validator.validate(request))
            .extracting(v -> v.getPropertyPath().toString())
            .contains("newPasswordMinimumLengthValid");
    }

    // TC-DTO-013
    @Test
    void shouldRejectMissingConfirmationPassword() {
        ChangePasswordRequest request =
                createValidPasswordChangeRequest();

        request.setConfirmPassword(null);

        assertThat(validator.validate(request))
            .extracting(v -> v.getPropertyPath().toString())
            .contains("confirmPassword");
    }

    // TC-DTO-014
    @Test
    void shouldRejectMismatchedConfirmationPassword() {

        ChangePasswordRequest request =
            createValidPasswordChangeRequest();

        request.setConfirmPassword("DifferentPassword123");

        assertThat(validator.validate(request))
            .extracting(v -> v.getPropertyPath().toString())
            .contains("confirmationMatching");
    }

    // TC-DTO-015
    @Test
    void shouldRejectCurrentPasswordExceedingBcryptLimit() {

        ChangePasswordRequest request =
            createValidPasswordChangeRequest();

        request.setCurrentPassword("\u00E9".repeat(37));

        assertThat(validator.validate(request))
            .extracting(v -> v.getPropertyPath().toString())
            .contains("currentPasswordLengthValid");
    }

    // TC-DTO-016
    @Test
    void shouldRejectNewPasswordExceedingBcryptLimit() {

        ChangePasswordRequest request =
            createValidPasswordChangeRequest();

        String password = "\u00E9".repeat(37);

        request.setNewPassword(password);
        request.setConfirmPassword(password);

        assertThat(validator.validate(request))
            .extracting(v -> v.getPropertyPath().toString())
            .contains("newPasswordLengthValid");
    }

    // TC-DTO-017
    @Test
    void shouldAcceptNewPasswordOfExactly72Bytes() {

        ChangePasswordRequest request =
            createValidPasswordChangeRequest();

        String password = "\u00E9".repeat(36);

        request.setNewPassword(password);
        request.setConfirmPassword(password);

        assertThat(validator.validate(request))
            .isEmpty();
    }

    // TC-DTO-018
    @Test
    void shouldCountUnicodeCodePointsCorrectly() {

        CreateUserRequest request = createValidRequest();

        String password = "\uD83D\uDE00".repeat(8);

        request.setPassword(password);

         assertThat(validator.validate(request))
             .extracting(v -> v.getPropertyPath().toString())
             .contains("passwordMinimumLengthValid");
    }

    // TC-DTO-019
    @Test
    void shouldPreserveWhitespaceInPassword() {

        ChangePasswordRequest request =
            createValidPasswordChangeRequest();

        String password = " NewPassword1234 ";

        request.setNewPassword(password);
        request.setConfirmPassword(password);

        assertThat(validator.validate(request))
            .isEmpty();

        assertThat(request.getNewPassword())
            .isEqualTo(password);
    }

    // Password change test fixture
    private ChangePasswordRequest
        createValidPasswordChangeRequest() {

        ChangePasswordRequest request =
                new ChangePasswordRequest();

        request.setCurrentPassword("OldPassword123");
        request.setNewPassword("NewPassword1234");
        request.setConfirmPassword("NewPassword1234");
        return request;
    }

    private CreateUserRequest createValidRequest() {

        CreateUserRequest request = new CreateUserRequest();

        request.setUserName("investigator01");
        request.setPassword("TestPassword123");
        request.setEmail("investigator@example.com");
        request.setFullName("Test Investigator");
        request.setPhoneNumber("9876543210");
        request.setRole(Role.Investigator);
        request.setActive(Active.Enable);

        return request;
    }
}