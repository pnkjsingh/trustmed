
package com.trustmed.userService.service.impl;

import java.time.Instant;

import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.trustmed.userService.dto.ChangePasswordRequest;
import com.trustmed.userService.entity.User;
import com.trustmed.userService.entity.UserSecurityAudit;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.enums.SecurityAuditEventType;
import com.trustmed.userService.exception.BadRequestException;
import com.trustmed.userService.repository.UserRepository;
import com.trustmed.userService.repository.UserSecurityAuditRepository;
import com.trustmed.userService.validation.PasswordPolicy;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserPasswordManagementService {

    private final UserRepository userRepository;

    private final PasswordEncoder passwordEncoder;

    private final UserSecurityAuditRepository auditRepository;


    @Transactional
    public void changePassword(
            String actorUserName,
            ChangePasswordRequest request) {

        // 1. Validate authenticated actor

        if (actorUserName == null
                || actorUserName.isBlank()) {

            throw new AccessDeniedException(
                    "Authenticated user is required");
        }

        // 2. Validate password change request

        validateRequest(request);

        // 3. Retrieve and lock the acting user's account

        User user = userRepository
                .findByUserNameForUpdate(actorUserName)
                .orElseThrow(() ->
                        new AccessDeniedException(
                                "Account unavailable"));

        // 4. Reject disabled accounts

        if (user.getActive() != Active.Enable) {

            throw new AccessDeniedException(
                    "Account is disabled");
        }

        String existingHash = user.getPassword();

        // 5. Verify current password

        if (!passwordEncoder.matches(
                request.getCurrentPassword(),
                existingHash)) {

            throw new BadRequestException(
                    "Current password is incorrect");
        }

        // 6. Reject reuse of current password

        if (passwordEncoder.matches(
                request.getNewPassword(),
                existingHash)) {

            throw new BadRequestException(
                    "New password must differ from current password");
        }

        // 7. Hash new password

        String newPasswordHash =
                passwordEncoder.encode(
                        request.getNewPassword());

        // 8. Update security information

        Instant now = Instant.now();

        user.setPassword(newPasswordHash);

        user.setPasswordChangedAt(now);

        user.setUpdatedAt(now);

        user.setSecurityVersion(
                Math.incrementExact(
                        user.getSecurityVersion()));

        // 9. Record successful password change event

        UserSecurityAudit audit =
                new UserSecurityAudit(
                        user.getUserName(),
                        user.getUserName(),
                        SecurityAuditEventType.PASSWORD_CHANGED,
                        now
                );

        auditRepository.save(audit);

        // The managed User entity is persisted through
        // JPA dirty checking within the transaction.
    }


    private void validateRequest(
            ChangePasswordRequest request) {

        if (request == null) {

            throw new BadRequestException(
                    "Password change request is required");
        }

        if (request.getCurrentPassword() == null
                || request.getCurrentPassword().isBlank()) {

            throw new BadRequestException(
                    "Current password is required");
        }

        if (!PasswordPolicy.fitsBcryptLimit(
                request.getCurrentPassword())) {

            throw new BadRequestException(
                    "Current password exceeds BCrypt input limits");
        }

        if (!PasswordPolicy.isValidNewPassword(
                request.getNewPassword())) {

            throw new BadRequestException(
                    "New password must contain at least 15 characters "
                    + "and cannot exceed 72 UTF-8 bytes");
        }

        if (request.getConfirmPassword() == null
                || request.getConfirmPassword().isBlank()) {

            throw new BadRequestException(
                    "Confirmation password is required");
        }

        if (!request.getNewPassword().equals(
                request.getConfirmPassword())) {

            throw new BadRequestException(
                    "New password and confirmation password must match");
        }
    }
}
