package com.trustmed.userService.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.trustmed.userService.dto.ChangePasswordRequest;
import com.trustmed.userService.entity.User;
import com.trustmed.userService.entity.UserSecurityAudit;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.enums.Role;
import com.trustmed.userService.enums.SecurityAuditEventType;
import com.trustmed.userService.exception.BadRequestException;
import com.trustmed.userService.repository.UserRepository;
import com.trustmed.userService.repository.UserSecurityAuditRepository;
import com.trustmed.userService.service.impl.UserPasswordManagementService;

@ExtendWith(MockitoExtension.class)
class UserPasswordManagementServiceTest {

    private static final String USERNAME = "investigator01";

    private static final String CURRENT_PASSWORD =
            "OldPassword123";

    private static final String NEW_PASSWORD =
            "NewPassword1234";

    private static final String OLD_HASH =
            "MOCK_OLD_PASSWORD_HASH";

    private static final String NEW_HASH =
            "MOCK_NEW_PASSWORD_HASH";

    private static final long OLD_SECURITY_VERSION = 5L;

    private static final Instant ORIGINAL_TIMESTAMP =
            Instant.parse("2025-01-01T10:00:00Z");

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private UserSecurityAuditRepository userSecurityAuditRepository;

    @InjectMocks
    private UserPasswordManagementService passwordManagementService;


    // TC-PWD-001
    @Test
    void shouldChangePasswordAndRecordSecurityAudit() {

        User user = createEnabledUser();

        ChangePasswordRequest request = createValidRequest();

        when(userRepository.findByUserNameForUpdate(USERNAME))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(CURRENT_PASSWORD, OLD_HASH))
                .thenReturn(true);

        when(passwordEncoder.matches(NEW_PASSWORD, OLD_HASH))
                .thenReturn(false);

        when(passwordEncoder.encode(NEW_PASSWORD))
                .thenReturn(NEW_HASH);

        Instant beforeChange = Instant.now();

        // Act
        passwordManagementService.changePassword(
                USERNAME, request);

        Instant afterChange = Instant.now();

        // Verify password updated
        assertThat(user.getPassword())
                .isEqualTo(NEW_HASH)
                .isNotEqualTo(NEW_PASSWORD)
                .isNotEqualTo(OLD_HASH);

        // Verify security version incremented
        assertThat(user.getSecurityVersion())
                .isEqualTo(OLD_SECURITY_VERSION + 1);

        // Verify timestamps
        assertThat(user.getPasswordChangedAt())
                .isBetween(beforeChange, afterChange);

        assertThat(user.getUpdatedAt())
                .isEqualTo(user.getPasswordChangedAt());

        // Capture security audit
        ArgumentCaptor<UserSecurityAudit> captor =
                ArgumentCaptor.forClass(UserSecurityAudit.class);

        verify(userSecurityAuditRepository)
                .save(captor.capture());

        UserSecurityAudit audit = captor.getValue();

        assertThat(audit.getUserName())
                .isEqualTo(USERNAME);

        assertThat(audit.getActorUserName())
                .isEqualTo(USERNAME);

        assertThat(audit.getEventType())
                .isEqualTo(
                    SecurityAuditEventType.PASSWORD_CHANGED);

        assertThat(audit.getOccurredAt())
                .isEqualTo(user.getPasswordChangedAt());

        verify(userRepository)
                .findByUserNameForUpdate(USERNAME);

        verify(passwordEncoder)
                .matches(CURRENT_PASSWORD, OLD_HASH);

        verify(passwordEncoder)
                .matches(NEW_PASSWORD, OLD_HASH);

        verify(passwordEncoder)
                .encode(NEW_PASSWORD);

        verifyNoMoreInteractions(
                userRepository,
                passwordEncoder,
                userSecurityAuditRepository
        );
    }


    // TC-PWD-002
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" "})
    void shouldRejectMissingAuthenticatedIdentity(
            String actorUserName) {

        ChangePasswordRequest request = createValidRequest();

        assertThatThrownBy(() ->
                passwordManagementService.changePassword(
                        actorUserName, request))
                .isInstanceOf(AccessDeniedException.class);

        verifyNoInteractions(
                userRepository,
                passwordEncoder,
                userSecurityAuditRepository
        );
    }


    // TC-PWD-003
    @Test
    void shouldRejectNullPasswordChangeRequest() {

        assertThatThrownBy(() ->
                passwordManagementService.changePassword(
                        USERNAME, null))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(
                userRepository,
                passwordEncoder,
                userSecurityAuditRepository
        );
    }


    // TC-PWD-004
    @Test
    void shouldRejectBlankCurrentPassword() {

        ChangePasswordRequest request = createValidRequest();

        request.setCurrentPassword(" ");

        assertInvalidRequest(request);
    }


    // TC-PWD-005
    @Test
    void shouldRejectOversizedCurrentPassword() {

        ChangePasswordRequest request = createValidRequest();

        request.setCurrentPassword("\u00E9".repeat(37));

        assertInvalidRequest(request);
    }


    // TC-PWD-006
    @Test
    void shouldRejectShortNewPassword() {

        ChangePasswordRequest request = createValidRequest();

        request.setNewPassword("A".repeat(14));
        request.setConfirmPassword("A".repeat(14));

        assertInvalidRequest(request);
    }


    // TC-PWD-007
    @Test
    void shouldRejectOversizedNewPassword() {

        ChangePasswordRequest request = createValidRequest();

        String oversizedPassword = "\u00E9".repeat(37);

        request.setNewPassword(oversizedPassword);
        request.setConfirmPassword(oversizedPassword);

        assertInvalidRequest(request);
    }


    // TC-PWD-008
    @Test
    void shouldRejectMissingConfirmationPassword() {

        ChangePasswordRequest request = createValidRequest();

        request.setConfirmPassword(null);

        assertInvalidRequest(request);
    }


    // TC-PWD-009
    @Test
    void shouldRejectPasswordConfirmationMismatch() {

        ChangePasswordRequest request = createValidRequest();

        request.setConfirmPassword("DifferentPassword123");

        assertInvalidRequest(request);
    }


    // TC-PWD-010
    @Test
    void shouldRejectNonexistentAccount() {

        when(userRepository.findByUserNameForUpdate(USERNAME))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                passwordManagementService.changePassword(
                        USERNAME, createValidRequest()))
                .isInstanceOf(AccessDeniedException.class);

        verify(userRepository)
                .findByUserNameForUpdate(USERNAME);

        verifyNoInteractions(
                passwordEncoder,
                userSecurityAuditRepository
        );
    }


    // TC-PWD-011
    @Test
    void shouldRejectDisabledAccount() {

        User user = createEnabledUser();

        user.setActive(Active.Disable);

        when(userRepository.findByUserNameForUpdate(USERNAME))
                .thenReturn(Optional.of(user));

        assertThatThrownBy(() ->
                passwordManagementService.changePassword(
                        USERNAME, createValidRequest()))
                .isInstanceOf(AccessDeniedException.class);

        assertSecurityStateUnchanged(user);

        verifyNoInteractions(
                passwordEncoder,
                userSecurityAuditRepository
        );
    }


    // TC-PWD-012
    @Test
    void shouldRejectIncorrectCurrentPassword() {

        User user = createEnabledUser();

        when(userRepository.findByUserNameForUpdate(USERNAME))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(CURRENT_PASSWORD, OLD_HASH))
                .thenReturn(false);

        assertThatThrownBy(() ->
                passwordManagementService.changePassword(
                        USERNAME, createValidRequest()))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining(
                        "Current password is incorrect");

        assertSecurityStateUnchanged(user);

        verify(passwordEncoder)
                .matches(CURRENT_PASSWORD, OLD_HASH);

        verify(passwordEncoder, never())
                .encode(anyString());

        verifyNoInteractions(userSecurityAuditRepository);
    }


    // TC-PWD-013
    @Test
    void shouldRejectReuseOfCurrentPassword() {

        User user = createEnabledUser();

        when(userRepository.findByUserNameForUpdate(USERNAME))
                .thenReturn(Optional.of(user));

        when(passwordEncoder.matches(CURRENT_PASSWORD, OLD_HASH))
                .thenReturn(true);

        when(passwordEncoder.matches(NEW_PASSWORD, OLD_HASH))
                .thenReturn(true);

        assertThatThrownBy(() ->
                passwordManagementService.changePassword(
                        USERNAME, createValidRequest()))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining(
                        "New password must differ from current password");

        assertSecurityStateUnchanged(user);

        verify(passwordEncoder, never())
                .encode(anyString());

        verifyNoInteractions(userSecurityAuditRepository);
    }


    // Helper methods

    private ChangePasswordRequest createValidRequest() {

        ChangePasswordRequest request =
                new ChangePasswordRequest();

        request.setCurrentPassword(CURRENT_PASSWORD);
        request.setNewPassword(NEW_PASSWORD);
        request.setConfirmPassword(NEW_PASSWORD);

        return request;
    }


    private User createEnabledUser() {

        User user = new User();

        user.setUserName(USERNAME);
        user.setRole(Role.Investigator);
        user.setActive(Active.Enable);
        user.setPassword(OLD_HASH);
        user.setSecurityVersion(OLD_SECURITY_VERSION);
        user.setCreatedAt(ORIGINAL_TIMESTAMP);
        user.setUpdatedAt(ORIGINAL_TIMESTAMP);
        user.setPasswordChangedAt(ORIGINAL_TIMESTAMP);

        return user;
    }


    private void assertInvalidRequest(
            ChangePasswordRequest request) {

        assertThatThrownBy(() ->
                passwordManagementService.changePassword(
                        USERNAME, request))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(
                userRepository,
                passwordEncoder,
                userSecurityAuditRepository
        );
    }


    private void assertSecurityStateUnchanged(User user) {

        assertThat(user.getPassword())
                .isEqualTo(OLD_HASH);

        assertThat(user.getSecurityVersion())
                .isEqualTo(OLD_SECURITY_VERSION);

        assertThat(user.getPasswordChangedAt())
                .isEqualTo(ORIGINAL_TIMESTAMP);

        assertThat(user.getUpdatedAt())
                .isEqualTo(ORIGINAL_TIMESTAMP);
    }
}