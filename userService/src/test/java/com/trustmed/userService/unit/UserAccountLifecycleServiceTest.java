
package com.trustmed.userService.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.access.AccessDeniedException;

import com.trustmed.userService.entity.User;
import com.trustmed.userService.entity.UserStatusAudit;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.enums.Role;
import com.trustmed.userService.exception.BadRequestException;
import com.trustmed.userService.exception.NotFoundException;
import com.trustmed.userService.repository.UserRepository;
import com.trustmed.userService.repository.UserStatusAuditRepository;
import com.trustmed.userService.service.impl.UserAccountLifecycleService;

@ExtendWith(MockitoExtension.class)
class UserAccountLifecycleServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserStatusAuditRepository auditRepository;

    @InjectMocks
    private UserAccountLifecycleService lifecycleService;

    private static final String ADMIN = "admin01";

    private static final String MANAGER = "manager01";

    private static final String INVESTIGATOR = "investigator01";

    private static final Instant ORIGINAL_TIMESTAMP =
            Instant.parse("2026-12-28T10:00:00Z");


    // TC-UL-001
    @ParameterizedTest
    @EnumSource(
        value = Role.class,
        names = {"Admin", "Manager"}
    )
    void shouldDisableInvestigator(Role actorRole) {

        User actor = createUser(
                "actor01", actorRole, Active.Enable);

        User target = createUser(
                INVESTIGATOR,
                Role.Investigator,
                Active.Enable);

        List<User> admins = actorRole == Role.Admin
                ? List.of(actor)
                : List.of();

        stubActor(actor, admins);
        stubTarget(target);

        lifecycleService.changeAccountStatus(
                INVESTIGATOR,
                Active.Disable,
                actor.getUserName(),
                "Account disabled for testing"
        );

        assertThat(target.getActive())
                .isEqualTo(Active.Disable);

        assertThat(target.getDisabledAt())
                .isNotNull();

        assertThat(target.getDisabledBy())
                .isEqualTo(actor.getUserName());

        assertThat(target.getUpdatedAt())
                .isEqualTo(target.getDisabledAt());

        UserStatusAudit audit = captureAudit();

        assertThat(audit.getUserName())
                .isEqualTo(INVESTIGATOR);

        assertThat(audit.getPreviousStatus())
                .isEqualTo(Active.Enable);

        assertThat(audit.getNewStatus())
                .isEqualTo(Active.Disable);

        assertThat(audit.getChangedBy())
                .isEqualTo(actor.getUserName());

        assertThat(audit.getChangedAt())
                .isEqualTo(target.getDisabledAt());

        assertThat(audit.getReason())
                .isEqualTo("Account disabled for testing");

        verify(userRepository, never())
                .deleteById(anyString());
    }


    // TC-UL-002
    @Test
    void shouldReEnableInvestigator() {

        User actor = createUser(
                MANAGER, Role.Manager, Active.Enable);

        User target = createUser(
                INVESTIGATOR,
                Role.Investigator,
                Active.Disable);

        target.setDisabledAt(ORIGINAL_TIMESTAMP);
        target.setDisabledBy(ADMIN);

        stubActor(actor, List.of());
        stubTarget(target);

        lifecycleService.changeAccountStatus(
                INVESTIGATOR,
                Active.Enable,
                MANAGER,
                "Account reactivated"
        );

        assertThat(target.getActive())
                .isEqualTo(Active.Enable);

        assertThat(target.getDisabledAt()).isNull();
        assertThat(target.getDisabledBy()).isNull();

        assertThat(target.getUpdatedAt())
                .isAfter(ORIGINAL_TIMESTAMP);

        UserStatusAudit audit = captureAudit();

        assertThat(audit.getPreviousStatus())
                .isEqualTo(Active.Disable);

        assertThat(audit.getNewStatus())
                .isEqualTo(Active.Enable);

        assertThat(audit.getChangedBy())
                .isEqualTo(MANAGER);
    }


    // TC-UL-003
    @Test
    void shouldAllowAdminToDisableAnotherAdmin() {

        User actor = createUser(
                ADMIN, Role.Admin, Active.Enable);

        User target = createUser(
                "admin02", Role.Admin, Active.Enable);

        stubActor(actor, List.of(actor, target));
        stubTarget(target);

        lifecycleService.changeAccountStatus(
                "admin02",
                Active.Disable,
                ADMIN,
                null
        );

        assertThat(target.getActive())
                .isEqualTo(Active.Disable);

        assertThat(actor.getActive())
                .isEqualTo(Active.Enable);

        assertThat(captureAudit().getChangedBy())
                .isEqualTo(ADMIN);
    }


    // TC-UL-004
    @Test
    void shouldAllowAdminToEnableAnotherAdmin() {

        User actor = createUser(
                ADMIN, Role.Admin, Active.Enable);

        User target = createUser(
                "admin02", Role.Admin, Active.Disable);

        target.setDisabledAt(ORIGINAL_TIMESTAMP);
        target.setDisabledBy(ADMIN);

        stubActor(actor, List.of(actor, target));
        stubTarget(target);

        lifecycleService.changeAccountStatus(
                "admin02",
                Active.Enable,
                ADMIN,
                null
        );

        assertThat(target.getActive())
                .isEqualTo(Active.Enable);

        assertThat(target.getDisabledAt()).isNull();
        assertThat(target.getDisabledBy()).isNull();

        assertThat(captureAudit().getNewStatus())
                .isEqualTo(Active.Enable);
    }


    // TC-UL-005
    @Test
    void shouldPreventLastAdminFromDisablingSelf() {

        User actor = createUser(
                ADMIN, Role.Admin, Active.Enable);

        stubActor(actor, List.of(actor));

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        ADMIN,
                        Active.Disable,
                        ADMIN,
                        null))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining(
                        "cannot disable your own account");

        assertThat(actor.getActive())
                .isEqualTo(Active.Enable);

        verifyNoInteractions(auditRepository);
    }


    // TC-UL-006
    @Test
    void shouldRejectSelfDisablementUsingDifferentCase() {

        User actor = createUser(
                ADMIN, Role.Admin, Active.Enable);

        User anotherAdmin = createUser(
                "admin02", Role.Admin, Active.Enable);

        stubActor(actor, List.of(actor, anotherAdmin));

        when(userRepository.findByUserNameForUpdate("ADMIN01"))
                .thenReturn(Optional.of(actor));

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        "ADMIN01",
                        Active.Disable,
                        ADMIN,
                        null))
                .isInstanceOf(AccessDeniedException.class);

        assertThat(actor.getActive())
                .isEqualTo(Active.Enable);

        verifyNoInteractions(auditRepository);
    }


    // TC-UL-007
    @ParameterizedTest
    @EnumSource(
        value = Role.class,
        names = {"Admin", "Manager"}
    )
    void shouldPreventManagerFromManagingHigherAccounts(
            Role targetRole) {

        User actor = createUser(
                MANAGER, Role.Manager, Active.Enable);

        User target = createUser(
                "target01", targetRole, Active.Enable);

        List<User> admins = targetRole == Role.Admin
                ? List.of(target)
                : List.of();

        stubActor(actor, admins);
        stubTarget(target);

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        "target01",
                        Active.Disable,
                        MANAGER,
                        null))
                .isInstanceOf(AccessDeniedException.class);

        assertThat(target.getActive())
                .isEqualTo(Active.Enable);

        verifyNoInteractions(auditRepository);
    }


    // TC-UL-008
    @Test
    void shouldRejectInvestigatorAsActor() {

        User actor = createUser(
                INVESTIGATOR,
                Role.Investigator,
                Active.Enable);

        stubActor(actor, List.of());

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        "investigator02",
                        Active.Disable,
                        INVESTIGATOR,
                        null))
                .isInstanceOf(AccessDeniedException.class);

        verify(userRepository, never())
                .findByUserNameForUpdate("investigator02");

        verifyNoInteractions(auditRepository);
    }


    // TC-UL-009
    @Test
    void shouldRejectDisabledActor() {

        User actor = createUser(
                ADMIN, Role.Admin, Active.Disable);

        stubActor(actor, List.of(actor));

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        INVESTIGATOR,
                        Active.Disable,
                        ADMIN,
                        null))
                .isInstanceOf(AccessDeniedException.class)
                .hasMessageContaining("disabled");

        verifyNoInteractions(auditRepository);
    }


    // TC-UL-010
    @Test
    void shouldRejectUnknownActor() {

        when(userRepository.findAllByRoleForUpdate(Role.Admin))
                .thenReturn(List.of());

        when(userRepository.findByUserNameForUpdate("unknown"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        INVESTIGATOR,
                        Active.Disable,
                        "unknown",
                        null))
                .isInstanceOf(AccessDeniedException.class);

        verifyNoInteractions(auditRepository);
    }


    // TC-UL-011
    @Test
    void shouldRejectNonexistentTarget() {

        User actor = createUser(
                ADMIN, Role.Admin, Active.Enable);

        stubActor(actor, List.of(actor));

        when(userRepository.findByUserNameForUpdate("missing"))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        "missing",
                        Active.Disable,
                        ADMIN,
                        null))
                .isInstanceOf(NotFoundException.class);

        verifyNoInteractions(auditRepository);
    }


    // TC-UL-012
    @ParameterizedTest
    @EnumSource(Active.class)
    void shouldPreserveDetailsOnRepeatedStatusRequest(
            Active existingStatus) {

        User actor = createUser(
                ADMIN, Role.Admin, Active.Enable);

        User target = createUser(
                INVESTIGATOR,
                Role.Investigator,
                existingStatus);

        if (existingStatus == Active.Disable) {
            target.setDisabledAt(ORIGINAL_TIMESTAMP);
            target.setDisabledBy("original-admin");
        }

        Instant originalDisabledAt =
                target.getDisabledAt();

        String originalDisabledBy =
                target.getDisabledBy();

        stubActor(actor, List.of(actor));
        stubTarget(target);

        lifecycleService.changeAccountStatus(
                INVESTIGATOR,
                existingStatus,
                ADMIN,
                "Repeated request"
        );

        assertThat(target.getActive())
                .isEqualTo(existingStatus);

        assertThat(target.getDisabledAt())
                .isEqualTo(originalDisabledAt);

        assertThat(target.getDisabledBy())
                .isEqualTo(originalDisabledBy);

        assertThat(target.getUpdatedAt())
                .isEqualTo(ORIGINAL_TIMESTAMP);

        verifyNoInteractions(auditRepository);
    }


    // TC-UL-013
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldRejectInvalidTargetUsername(
            String targetName) {

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        targetName,
                        Active.Disable,
                        ADMIN,
                        null))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(
                userRepository,
                auditRepository);
    }


    // TC-UL-014
    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void shouldRejectInvalidActorUsername(
            String actorName) {

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        INVESTIGATOR,
                        Active.Disable,
                        actorName,
                        null))
                .isInstanceOf(AccessDeniedException.class);

        verifyNoInteractions(
                userRepository,
                auditRepository);
    }


    // TC-UL-015
    @Test
    void shouldRejectNullAccountStatus() {

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        INVESTIGATOR,
                        null,
                        ADMIN,
                        null))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(
                userRepository,
                auditRepository);
    }


    // TC-UL-016
    @Test
    void shouldRejectOversizedReason() {

        String reason = "A".repeat(501);

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        INVESTIGATOR,
                        Active.Disable,
                        ADMIN,
                        reason))
                .isInstanceOf(BadRequestException.class);

        verifyNoInteractions(
                userRepository,
                auditRepository);
    }


    // TC-UL-017
    @Test
    void shouldPropagateAuditPersistenceFailure() {

        User actor = createUser(
                ADMIN, Role.Admin, Active.Enable);

        User target = createUser(
                INVESTIGATOR,
                Role.Investigator,
                Active.Enable);

        stubActor(actor, List.of(actor));
        stubTarget(target);

        DataIntegrityViolationException expectedException =
                new DataIntegrityViolationException(
                        "Audit insertion failed");

        when(auditRepository.save(any(UserStatusAudit.class)))
                .thenThrow(expectedException);

        assertThatThrownBy(() ->
                lifecycleService.changeAccountStatus(
                        INVESTIGATOR,
                        Active.Disable,
                        ADMIN,
                        null))
                .isSameAs(expectedException);

        verify(auditRepository, times(1))
                .save(any(UserStatusAudit.class));
    }


    // Helper methods

    private User createUser(
            String username,
            Role role,
            Active status) {

        User user = new User();

        user.setUserName(username);
        user.setRole(role);
        user.setActive(status);

        user.setEmail(username + "@example.com");
        user.setPassword("MOCK_PASSWORD_HASH");

        user.setCreatedAt(ORIGINAL_TIMESTAMP);
        user.setUpdatedAt(ORIGINAL_TIMESTAMP);

        return user;
    }


    private void stubActor(
            User actor,
            List<User> admins) {

        when(userRepository.findAllByRoleForUpdate(Role.Admin))
                .thenReturn(admins);

        when(userRepository.findByUserNameForUpdate(
                actor.getUserName()))
                .thenReturn(Optional.of(actor));
    }


    private void stubTarget(User target) {

        when(userRepository.findByUserNameForUpdate(
                target.getUserName()))
                .thenReturn(Optional.of(target));
    }


    private UserStatusAudit captureAudit() {

        ArgumentCaptor<UserStatusAudit> captor =
                ArgumentCaptor.forClass(UserStatusAudit.class);

        verify(auditRepository, times(1))
                .save(captor.capture());

        return captor.getValue();
    }
}
