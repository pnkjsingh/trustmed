package com.trustmed.userService.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.SQLException;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.core.NestedExceptionUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.dao.PersistenceExceptionTranslationAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.annotation.DirtiesContext;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.transaction.PlatformTransactionManager;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;

import com.trustmed.userService.config.PasswordEncoderConfig;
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

import static org.assertj.core.api.Assertions.catchThrowable;

@DataJpaTest(showSql = false)

@ImportAutoConfiguration(
        PersistenceExceptionTranslationAutoConfiguration.class
)

@Import({
        UserPasswordManagementService.class,
        PasswordEncoderConfig.class
})

@ActiveProfiles("user-it")

@AutoConfigureTestDatabase(
        replace = AutoConfigureTestDatabase.Replace.NONE
)

@TestPropertySource(properties = {
        "spring.datasource.url=jdbc:mysql://127.0.0.1:3307/trustmed_user_it",
        "spring.datasource.username=trustmed_user_tester",
        "spring.datasource.password=${TRUSTMED_USER_IT_PASSWORD}",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})

@Transactional(propagation = Propagation.NOT_SUPPORTED)

@DirtiesContext(
        classMode = DirtiesContext.ClassMode.AFTER_CLASS
)

class UserPasswordManagementIntegrationTest {

    private static final String USERNAME =
            "password-test-user";

    private static final String CURRENT_PASSWORD =
            "OriginalPassword123";

    private static final String NEW_PASSWORD =
            "UpdatedPassword123";

    private static final String SECOND_NEW_PASSWORD =
            "AnotherPassword456";

    private static final Instant ORIGINAL_TIMESTAMP =
            Instant.parse("2025-01-01T10:00:00Z");

    @Autowired
    private UserPasswordManagementService passwordManagementService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private UserSecurityAuditRepository userSecurityAuditRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private PlatformTransactionManager transactionManager;

    @BeforeEach
    void cleanDatabase() {

        // Verify isolated integration test database
        assertThat(jdbcTemplate.queryForObject(
                "SELECT DATABASE()", String.class))
                .isEqualTo("trustmed_user_it");

        assertThat(jdbcTemplate.queryForObject(
                "SELECT CURRENT_USER()", String.class))
                .isEqualTo("trustmed_user_tester@%");

        // Delete dependent records first
        jdbcTemplate.update(
                "DELETE FROM user_security_audit");

        jdbcTemplate.update(
                "DELETE FROM user_status_audit");

        userRepository.deleteAll();
    }


    // TC-PWD-IT-001
    @Test
    void shouldPersistPasswordChangeAndSecurityAudit() {

        User originalUser = createUser(Active.Enable);

        String originalHash = originalUser.getPassword();

        // Act
        passwordManagementService.changePassword(
                USERNAME,
                createRequest(CURRENT_PASSWORD, NEW_PASSWORD)
        );

        // Reload from MySQL
        User updatedUser = findUser();

        // Verify real BCrypt authentication
        assertThat(passwordEncoder.matches(
                NEW_PASSWORD, updatedUser.getPassword()))
                .isTrue();

        assertThat(passwordEncoder.matches(
                CURRENT_PASSWORD, updatedUser.getPassword()))
                .isFalse();

        // Verify plaintext password is not stored
        assertThat(updatedUser.getPassword())
                .isNotEqualTo(NEW_PASSWORD)
                .isNotEqualTo(originalHash);

        // Verify security version
        assertThat(updatedUser.getSecurityVersion())
                .isEqualTo(1L);

        // Verify timestamps
        assertThat(updatedUser.getPasswordChangedAt())
                .isAfter(ORIGINAL_TIMESTAMP);

        assertThat(updatedUser.getUpdatedAt())
                .isEqualTo(updatedUser.getPasswordChangedAt());

        // Verify audit history
        List<UserSecurityAudit> audits =
                findSecurityAudits();

        assertThat(audits).hasSize(1);

        UserSecurityAudit audit = audits.get(0);

        assertThat(audit.getUserName())
                .isEqualTo(USERNAME);

        assertThat(audit.getActorUserName())
                .isEqualTo(USERNAME);

        assertThat(audit.getEventType())
                .isEqualTo(
                        SecurityAuditEventType.PASSWORD_CHANGED);

        assertThat(audit.getOccurredAt())
                .isEqualTo(updatedUser.getPasswordChangedAt());

        System.out.println(
                "TC-PWD-IT-001: Password change persisted successfully!"
        );
    }


    // TC-PWD-IT-002
    @Test
    void shouldRejectIncorrectCurrentPasswordWithoutDatabaseChanges() {

        User originalUser = createUser(Active.Enable);

        assertThatThrownBy(() ->
                passwordManagementService.changePassword(
                        USERNAME,
                        createRequest(
                                "IncorrectPassword123",
                                NEW_PASSWORD)))
                .isInstanceOf(BadRequestException.class);

        assertSecurityStateUnchanged(originalUser);

        System.out.println(
                "TC-PWD-IT-002: Incorrect password rejected!"
        );
    }


    // TC-PWD-IT-003
    @Test
    void shouldRejectPasswordChangeForDisabledAccount() {

        User originalUser = createUser(Active.Disable);

        assertThatThrownBy(() ->
                passwordManagementService.changePassword(
                        USERNAME,
                        createRequest(
                                CURRENT_PASSWORD,
                                NEW_PASSWORD)))
                .isInstanceOf(AccessDeniedException.class);

        assertSecurityStateUnchanged(originalUser);

        assertThat(findUser().getActive())
                .isEqualTo(Active.Disable);

        System.out.println(
                "TC-PWD-IT-003: Disabled account rejected!"
        );
    }


    // TC-PWD-IT-004
    @Test
    void shouldRejectPasswordReuseWithoutDatabaseChanges() {

        User originalUser = createUser(Active.Enable);

        assertThatThrownBy(() ->
                passwordManagementService.changePassword(
                        USERNAME,
                        createRequest(
                                CURRENT_PASSWORD,
                                CURRENT_PASSWORD)))
                .isInstanceOf(BadRequestException.class);

        assertSecurityStateUnchanged(originalUser);

        System.out.println(
                "TC-PWD-IT-004: Existing password reuse rejected!"
        );
    }


    // TC-PWD-IT-005
    @Test
    void shouldPreserveCompletePasswordChangeAuditHistory() {

        createUser(Active.Enable);

        // First password change
        passwordManagementService.changePassword(
                USERNAME,
                createRequest(CURRENT_PASSWORD, NEW_PASSWORD)
        );

        User firstUpdate = findUser();

        assertThat(firstUpdate.getSecurityVersion())
                .isEqualTo(1L);

        assertThat(findSecurityAudits())
                .hasSize(1);

        // Second password change
        passwordManagementService.changePassword(
                USERNAME,
                createRequest(
                        NEW_PASSWORD,
                        SECOND_NEW_PASSWORD)
        );

        User secondUpdate = findUser();

        // Verify current password
        assertThat(passwordEncoder.matches(
                SECOND_NEW_PASSWORD,
                secondUpdate.getPassword()))
                .isTrue();

        // Previous password must no longer authenticate
        assertThat(passwordEncoder.matches(
                NEW_PASSWORD,
                secondUpdate.getPassword()))
                .isFalse();

        // Verify security version incremented twice
        assertThat(secondUpdate.getSecurityVersion())
                .isEqualTo(2L);

        // Verify complete audit history
        List<UserSecurityAudit> audits =
                findSecurityAudits();

        assertThat(audits).hasSize(2);

        assertThat(audits)
                .extracting(UserSecurityAudit::getEventType)
                .containsOnly(
                        SecurityAuditEventType.PASSWORD_CHANGED);

        assertThat(audits)
                .extracting(UserSecurityAudit::getActorUserName)
                .containsOnly(USERNAME);

        assertThat(audits)
                .extracting(UserSecurityAudit::getAuditId)
                .doesNotHaveDuplicates();

        System.out.println(
                "TC-PWD-IT-005: Password audit history preserved!"
        );
    }

 // TC-PWD-IT-006
    @Test
    void shouldPreventConcurrentPasswordChangesUsingSameCurrentPassword()
            throws Exception {

        // Arrange
        createUser(Active.Enable);

        TransactionTemplate transactionTemplate =
                new TransactionTemplate(transactionManager);

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        CountDownLatch firstPasswordChanged =
                new CountDownLatch(1);

        CountDownLatch secondRequestStarted =
                new CountDownLatch(1);

        CountDownLatch allowFirstCommit =
                new CountDownLatch(1);

        try {

            // Request A
            Future<?> firstRequest = executor.submit(() -> {

                transactionTemplate.executeWithoutResult(status -> {

                    passwordManagementService.changePassword(
                            USERNAME,
                            createRequest(
                                    CURRENT_PASSWORD,
                                    NEW_PASSWORD)
                    );

                    // Signal that password change has occurred,
                    // but the transaction has not committed.
                    firstPasswordChanged.countDown();

                    // Hold the transaction and database lock.
                    awaitLatch(allowFirstCommit);
                });
            });

            // Wait until Request A has updated the password.
            assertThat(firstPasswordChanged.await(
                    60, TimeUnit.SECONDS))
                    .isTrue();

            // Request B uses the same original password.
            Future<?> secondRequest = executor.submit(() -> {

                secondRequestStarted.countDown();

                passwordManagementService.changePassword(
                        USERNAME,
                        createRequest(
                                CURRENT_PASSWORD,
                                SECOND_NEW_PASSWORD)
                );
            });

            assertThat(secondRequestStarted.await(
                    60, TimeUnit.SECONDS))
                    .isTrue();

            // Verify Request B cannot complete while
            // Request A holds its transaction open.
            assertThatThrownBy(() ->
                    secondRequest.get(1, TimeUnit.SECONDS))
                    .isInstanceOf(TimeoutException.class);

            // Allow Request A to commit.
            allowFirstCommit.countDown();

            // Request A must succeed.
            firstRequest.get(90, TimeUnit.SECONDS);

            // Request B must fail because the original
            // password is no longer valid.
            assertThatThrownBy(() ->
                    secondRequest.get(90, TimeUnit.SECONDS))
                    .isInstanceOf(ExecutionException.class)
                    .hasCauseInstanceOf(BadRequestException.class)
                    .hasRootCauseMessage(
                            "Current password is incorrect");

            // Reload committed user from MySQL.
            User persistedUser = findUser();

            // Verify first request's password is retained.
            assertThat(passwordEncoder.matches(
                    NEW_PASSWORD,
                    persistedUser.getPassword()))
                    .isTrue();

            // Verify second request did not overwrite it.
            assertThat(passwordEncoder.matches(
                    SECOND_NEW_PASSWORD,
                    persistedUser.getPassword()))
                    .isFalse();

            // Verify original password is invalid.
            assertThat(passwordEncoder.matches(
                    CURRENT_PASSWORD,
                    persistedUser.getPassword()))
                    .isFalse();

            // Only one successful password change.
            assertThat(persistedUser.getSecurityVersion())
                    .isEqualTo(1L);

            // Only one successful security audit event.
            List<UserSecurityAudit> audits =
                    findSecurityAudits();

            assertThat(audits).hasSize(1);

            assertThat(audits.get(0).getEventType())
                    .isEqualTo(
                            SecurityAuditEventType.PASSWORD_CHANGED);

            System.out.println(
                    "TC-PWD-IT-006: Concurrent password change prevented!"
            );

        } finally {

            // Ensure the first transaction is released
            // even if an assertion fails.
            allowFirstCommit.countDown();

            executor.shutdown();

            if (!executor.awaitTermination(
                    60, TimeUnit.SECONDS)) {

                executor.shutdownNow();
            }
        }
    }

 // TC-PWD-IT-007
    @Test
    void shouldRollbackPasswordChangeWhenSecurityAuditFails() {

        // Arrange
        User originalUser = createUser(Active.Enable);

        // Introduce a temporary database constraint
        // that rejects the security audit record.

        jdbcTemplate.execute("""
            ALTER TABLE user_security_audit
            ADD CONSTRAINT chk_pwd_it_reject_audit
            CHECK (user_name <> 'password-test-user')
            """);

        try {

            // Act
            Throwable failure = catchThrowable(() ->
                    passwordManagementService.changePassword(
                            USERNAME,
                            createRequest(
                                    CURRENT_PASSWORD,
                                    NEW_PASSWORD)
                    )
            );

            // Verify that the operation failed
            assertThat(failure).isNotNull();

            // Verify actual database constraint violation
            Throwable rootCause =
                    NestedExceptionUtils.getMostSpecificCause(
                            failure);

            assertThat(rootCause)
                    .isInstanceOfSatisfying(
                            SQLException.class,
                            sqlException -> {

                                assertThat(sqlException.getErrorCode())
                                        .isEqualTo(3819);

                                assertThat(sqlException.getMessage())
                                        .contains("chk_pwd_it_reject_audit");
                            });

            // Reload the committed record from MySQL
            User persistedUser = findUser();

            // Original password must remain valid
            assertThat(passwordEncoder.matches(
                    CURRENT_PASSWORD,
                    persistedUser.getPassword()))
                    .isTrue();

            // New password must not authenticate
            assertThat(passwordEncoder.matches(
                    NEW_PASSWORD,
                    persistedUser.getPassword()))
                    .isFalse();

            // Verify password hash, security version,
            // timestamps and audit history
            assertSecurityStateUnchanged(originalUser);

        } finally {

            // Always remove the temporary constraint
            jdbcTemplate.execute("""
                ALTER TABLE user_security_audit
                DROP CHECK chk_pwd_it_reject_audit
                """);
        }

        System.out.println(
                "TC-PWD-IT-007: Password change rolled back after audit failure!"
        );
    }

 // TC-PWD-IT-008
    @Test
    void shouldRollbackFlushedPasswordAndAuditChanges() {

        // Arrange
        User originalUser = createUser(Active.Enable);

        TransactionTemplate transactionTemplate =
                new TransactionTemplate(transactionManager);

        // Act and assert
        assertThatThrownBy(() ->

                transactionTemplate.executeWithoutResult(status -> {

                    passwordManagementService.changePassword(
                            USERNAME,
                            createRequest(
                                    CURRENT_PASSWORD,
                                    NEW_PASSWORD)
                    );

                    // Force pending JPA changes to MySQL
                    userRepository.flush();

                    // Verify the changed security version
                    // inside the active transaction
                    Long securityVersion =
                            jdbcTemplate.queryForObject(
                                    """
                                    SELECT security_version
                                    FROM `user`
                                    WHERE user_name = ?
                                    """,
                                    Long.class,
                                    USERNAME
                            );

                    assertThat(securityVersion)
                            .isEqualTo(1L);

                    // Verify audit record exists inside
                    // the uncommitted transaction
                    Long auditCount =
                            jdbcTemplate.queryForObject(
                                    """
                                    SELECT COUNT(*)
                                    FROM user_security_audit
                                    WHERE user_name = ?
                                    """,
                                    Long.class,
                                    USERNAME
                            );

                    assertThat(auditCount)
                            .isEqualTo(1L);

                    // Simulate failure before commit
                    throw new IllegalStateException(
                            "Simulated transaction failure");
                })

        ).isInstanceOf(IllegalStateException.class)
         .hasMessage("Simulated transaction failure");

        // Verify committed database state after rollback
        assertSecurityStateUnchanged(originalUser);

        User persistedUser = findUser();

        assertThat(passwordEncoder.matches(
                CURRENT_PASSWORD,
                persistedUser.getPassword()))
                .isTrue();

        assertThat(passwordEncoder.matches(
                NEW_PASSWORD,
                persistedUser.getPassword()))
                .isFalse();

        System.out.println(
                "TC-PWD-IT-008: Flushed password and audit changes rolled back!"
        );
    }

    // Helper methods
    private User createUser(Active active) {

        User user = new User();

        user.setUserName(USERNAME);
        user.setEmail("password-test@example.com");
        user.setFullName("Password Test Investigator");
        user.setPhoneNumber("9876543210");
        user.setRole(Role.Investigator);
        user.setActive(active);

        user.setPassword(
                passwordEncoder.encode(CURRENT_PASSWORD));

        user.setCreatedAt(ORIGINAL_TIMESTAMP);
        user.setUpdatedAt(ORIGINAL_TIMESTAMP);
        user.setPasswordChangedAt(ORIGINAL_TIMESTAMP);
        user.setSecurityVersion(0L);

        return userRepository.saveAndFlush(user);
    }


    private ChangePasswordRequest createRequest(
            String currentPassword,
            String newPassword) {

        ChangePasswordRequest request =
                new ChangePasswordRequest();

        request.setCurrentPassword(currentPassword);
        request.setNewPassword(newPassword);
        request.setConfirmPassword(newPassword);

        return request;
    }


    private User findUser() {

        return userRepository.findById(USERNAME)
                .orElseThrow();
    }


    private List<UserSecurityAudit> findSecurityAudits() {

        return userSecurityAuditRepository
                .findByUserNameOrderByOccurredAtDescAuditIdDesc(
                        USERNAME);
    }


    private void assertSecurityStateUnchanged(
            User originalUser) {

        User persistedUser = findUser();

        assertThat(persistedUser.getPassword())
                .isEqualTo(originalUser.getPassword());

        assertThat(persistedUser.getSecurityVersion())
                .isEqualTo(originalUser.getSecurityVersion());

        assertThat(persistedUser.getPasswordChangedAt())
                .isEqualTo(originalUser.getPasswordChangedAt());

        assertThat(persistedUser.getUpdatedAt())
                .isEqualTo(originalUser.getUpdatedAt());

        assertThat(findSecurityAudits())
                .isEmpty();
    }

    private void awaitLatch(CountDownLatch latch) {

        try {

            if (!latch.await(60, TimeUnit.SECONDS)) {

                throw new IllegalStateException(
                        "Timed out while waiting for concurrency test latch");
            }

        } catch (InterruptedException exception) {

            Thread.currentThread().interrupt();

            throw new IllegalStateException(
                    "Concurrency test interrupted",
                    exception);
        }
    }
}