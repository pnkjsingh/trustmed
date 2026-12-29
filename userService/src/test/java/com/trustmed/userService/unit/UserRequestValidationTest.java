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
            .contains("password");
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

        ChangePasswordRequest request =	new ChangePasswordRequest();

        request.setCurrentPassword("");
        request.setNewPassword("short");

        assertThat(validator.validate(request))
            .extracting(v -> v.getPropertyPath().toString())
            .contains("currentPassword", "newPassword");
    }

    // TC-DTO-009
    @Test
    void shouldAcceptValidChangePasswordRequest() {

        ChangePasswordRequest request = new ChangePasswordRequest();

        request.setCurrentPassword("OldPassword123");
        request.setNewPassword("NewPassword456");

        assertThat(validator.validate(request))
            .isEmpty();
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