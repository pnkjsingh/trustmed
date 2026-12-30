package com.trustmed.userService.service.impl;

import java.time.Instant;
import java.util.List;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trustmed.userService.entity.User;
import com.trustmed.userService.entity.UserStatusAudit;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.enums.Role;
import com.trustmed.userService.exception.BadRequestException;
import com.trustmed.userService.exception.NotFoundException;
import com.trustmed.userService.exception.UserAccountConflictException;
import com.trustmed.userService.repository.UserRepository;
import com.trustmed.userService.repository.UserStatusAuditRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserAccountLifecycleService {

    private final UserRepository userRepository;

    private final UserStatusAuditRepository auditRepository;

    @Transactional
    public void changeAccountStatus(
            String targetUserName,
            Active requestedStatus,
            String actorUserName,
            String reason) {

        // 1. Validate request

        if (targetUserName == null
                || targetUserName.isBlank()) {

            throw new BadRequestException(
                    "Target username is required");
        }

        if (requestedStatus == null) {

            throw new BadRequestException(
                    "Account status is required");
        }

        if (actorUserName == null
                || actorUserName.isBlank()) {

            throw new AccessDeniedException(
                    "Authenticated actor is required");
        }

        if (reason != null && reason.length() > 500) {

            throw new BadRequestException(
                    "Reason cannot exceed 500 characters");
        }

        // 2. Lock administrative accounts

        List<User> admins =
                userRepository.findAllByRoleForUpdate(
                        Role.Admin);

        // 3. Retrieve and lock the acting user

        User actor = userRepository
                .findByUserNameForUpdate(actorUserName)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Invalid acting user"));

        if (actor.getActive() != Active.Enable) {

            throw new AccessDeniedException(
                    "Acting account is disabled");
        }

        if (actor.getRole() != Role.Admin
                && actor.getRole() != Role.Manager) {

            throw new AccessDeniedException(
                    "Account status modification is not permitted");
        }

        // 4. Retrieve and lock the target user

        User target = userRepository
                .findByUserNameForUpdate(targetUserName)
                .orElseThrow(() ->
                        new NotFoundException(
                                "User not found: "
                                + targetUserName));

        // 5. Validate lifecycle permissions

        validatePermissions(
                actor,
                target,
                requestedStatus);

        // 6. Idempotency check

        Active previousStatus = target.getActive();

        if (previousStatus == requestedStatus) {
            return;
        }

        // 7. Protect the last enabled Admin

        if (target.getRole() == Role.Admin
                && requestedStatus == Active.Disable) {

            long enabledAdminCount = admins.stream()
                    .filter(admin ->
                            admin.getActive() == Active.Enable)
                    .count();

            if (enabledAdminCount <= 1) {

                throw new UserAccountConflictException(
                        "The last enabled Admin cannot be disabled");
            }
        }

        // 8. Update account status and metadata

        Instant now = Instant.now();

        target.setActive(requestedStatus);
        target.setUpdatedAt(now);

        if (requestedStatus == Active.Disable) {

            target.setDisabledAt(now);
            target.setDisabledBy(actor.getUserName());

        } else {

            target.setDisabledAt(null);
            target.setDisabledBy(null);
        }

        // 9. Record the status transition

        UserStatusAudit audit = new UserStatusAudit(
                target.getUserName(),
                previousStatus,
                requestedStatus,
                actor.getUserName(),
                now,
                reason
        );

        auditRepository.save(audit);

        // The managed target entity is persisted
        // through JPA dirty checking at transaction flush.
    }

    private void validatePermissions(
            User actor,
            User target,
            Active requestedStatus) {

        // Prevent self-disablement

        if (requestedStatus == Active.Disable
                && actor.getUserName()
                        .equals(target.getUserName())) {

            throw new AccessDeniedException(
                    "You cannot disable your own account");
        }

        // Admin can manage all other roles

        if (actor.getRole() == Role.Admin) {
            return;
        }

        // Manager can manage Investigators only

        if (actor.getRole() == Role.Manager
                && target.getRole() == Role.Investigator) {

            return;
        }

        throw new AccessDeniedException(
                "You are not authorized to modify this account");
    }
}