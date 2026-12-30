package com.trustmed.userService.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.autoconfigure.dao.PersistenceExceptionTranslationAutoConfiguration;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.boot.test.mock.mockito.SpyBean;
import org.springframework.context.annotation.Import;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.trustmed.userService.config.PasswordEncoderConfig;
import com.trustmed.userService.dto.CreateUserRequest;
import com.trustmed.userService.entity.User;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.enums.Role;
import com.trustmed.userService.exception.BadRequestException;
import com.trustmed.userService.repository.UserInsertRepository;
import com.trustmed.userService.repository.UserRepository;
import com.trustmed.userService.service.impl.UserServiceImpl;
import org.springframework.test.annotation.DirtiesContext;

@DataJpaTest(showSql = false)

@ImportAutoConfiguration(
    PersistenceExceptionTranslationAutoConfiguration.class
)

@ActiveProfiles("user-it")

@AutoConfigureTestDatabase(
    replace = AutoConfigureTestDatabase.Replace.NONE
)
@TestPropertySource(properties = {
    "spring.datasource.url=jdbc:mysql://127.0.0.1:3307/trustmed_user_it",
    "spring.datasource.username=trustmed_user_tester",
    "spring.datasource.password=${TRUSTMED_USER_IT_PASSWORD}",
    "spring.jpa.hibernate.ddl-auto=create-drop",
    "spring.cloud.config.enabled=false",
    "spring.cloud.discovery.enabled=false",
    "eureka.client.enabled=false"
})

@Import({
    UserServiceImpl.class,
    UserInsertRepository.class,
    PasswordEncoderConfig.class
})
@DirtiesContext(
	    classMode = DirtiesContext.ClassMode.AFTER_CLASS
	)
@Transactional(propagation = Propagation.NOT_SUPPORTED)
class UserCreationIntegrationTest {

    @Autowired
    private UserServiceImpl userService;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @SpyBean
    private PasswordEncoder passwordEncoder;

    private static final String RAW_PASSWORD =
            "TestPassword123";

    @BeforeEach
    void cleanDatabase() {

        // Safety check: never clean an unintended database
        assertThat(jdbcTemplate.queryForObject(
                "SELECT DATABASE()", String.class))
                .isEqualTo("trustmed_user_it");

        assertThat(jdbcTemplate.queryForObject(
                "SELECT CURRENT_USER()", String.class))
                .isEqualTo("trustmed_user_tester@%");

        jdbcTemplate.update("DELETE FROM `user`");
    }

    // TC-UC-IT-001
    @Test
    void shouldCreateUserSuccessfully() {

        CreateUserRequest request = createRequest(
                "user-it-001",
                "user001@example.com",
                "Test User One");

        User createdUser = userService.createUser(request);

        User savedUser = userRepository
                .findById(createdUser.getUserName())
                .orElseThrow();

        assertThat(userRepository.count())
                .isEqualTo(1);

        assertThat(savedUser.getEmail())
                .isEqualTo("user001@example.com");

        assertThat(savedUser.getRole())
                .isEqualTo(Role.Investigator);

        assertThat(savedUser.getActive())
                .isEqualTo(Active.Enable);

        assertThat(savedUser.getCreatedAt())
                .isNotNull();
    }

    // TC-UC-IT-002
    @Test
    void shouldRejectDuplicateUsername() {

        userService.createUser(createRequest(
                "duplicate-user",
                "first@example.com",
                "First User"));

        CreateUserRequest duplicate = createRequest(
                "duplicate-user",
                "second@example.com",
                "Second User");

        assertThatThrownBy(() ->
                userService.createUser(duplicate))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Username already exists");

        assertThat(userRepository.count())
                .isEqualTo(1);
    }

    // TC-UC-IT-003
    @Test
    void shouldRejectDuplicateEmail() {

        userService.createUser(createRequest(
                "user-first",
                "duplicate@example.com",
                "First User"));

        CreateUserRequest duplicate = createRequest(
                "user-second",
                "duplicate@example.com",
                "Second User");

        assertThatThrownBy(() ->
                userService.createUser(duplicate))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Email already registered");

        assertThat(userRepository.count())
                .isEqualTo(1);
    }

    // TC-UC-IT-004
    @Test
    void shouldPreventConcurrentDuplicateUsername()
            throws Exception {

        CreateUserRequest first = createRequest(
                "concurrent-user",
                "first@example.com",
                "First User");

        CreateUserRequest second = createRequest(
                "concurrent-user",
                "second@example.com",
                "Second User");

        List<CreationResult> results =
                executeConcurrentCreation(first, second);

        assertSingleSuccessfulCreation(results);
    }

    // TC-UC-IT-005
    @Test
    void shouldPreventConcurrentDuplicateEmail()
            throws Exception {

        CreateUserRequest first = createRequest(
                "concurrent-user-01",
                "shared@example.com",
                "First User");

        CreateUserRequest second = createRequest(
                "concurrent-user-02",
                "shared@example.com",
                "Second User");

        List<CreationResult> results =
                executeConcurrentCreation(first, second);

        assertSingleSuccessfulCreation(results);
    }

    // TC-UC-IT-006
    @Test
    void shouldPreserveOriginalUserAfterDuplicateAttempt() {

        CreateUserRequest original = createRequest(
                "original-user",
                "original@example.com",
                "Original Investigator");

        User created = userService.createUser(original);

        String originalHash = created.getPassword();

        CreateUserRequest duplicate = createRequest(
                "original-user",
                "changed@example.com",
                "Changed Investigator");

        duplicate.setPassword("DifferentPassword456");
        duplicate.setRole(Role.Admin);
        duplicate.setActive(Active.Disable);

        assertThatThrownBy(() ->
                userService.createUser(duplicate))
                .isInstanceOf(BadRequestException.class);

        User savedUser = userRepository
                .findById("original-user")
                .orElseThrow();

        assertThat(savedUser.getEmail())
                .isEqualTo("original@example.com");

        assertThat(savedUser.getFullName())
                .isEqualTo("Original Investigator");

        assertThat(savedUser.getPassword())
                .isEqualTo(originalHash);

        assertThat(savedUser.getRole())
                .isEqualTo(Role.Investigator);

        assertThat(savedUser.getActive())
                .isEqualTo(Active.Enable);
    }

    // TC-UC-IT-007
    @Test
    void shouldStoreValidBCryptPasswordHash() {

        userService.createUser(createRequest(
                "bcrypt-user",
                "bcrypt@example.com",
                "BCrypt User"));

        User savedUser = userRepository
                .findById("bcrypt-user")
                .orElseThrow();

        assertThat(savedUser.getPassword())
                .isNotEqualTo(RAW_PASSWORD);

        assertThat(passwordEncoder.matches(
                RAW_PASSWORD,
                savedUser.getPassword()))
                .isTrue();

        assertThat(passwordEncoder.matches(
                "WrongPassword123",
                savedUser.getPassword()))
                .isFalse();
    }

    private List<CreationResult> executeConcurrentCreation(
            CreateUserRequest first,
            CreateUserRequest second) throws Exception {

        CyclicBarrier barrier = new CyclicBarrier(2);

        // Both requests must complete the duplicate
        // pre-checks before proceeding with insertion.
        doAnswer(invocation -> {

            barrier.await(30, TimeUnit.SECONDS);

            return invocation.callRealMethod();

        }).when(passwordEncoder)
          .encode(any(CharSequence.class));

        ExecutorService executor =
                Executors.newFixedThreadPool(2);

        try {

            Future<CreationResult> firstFuture =
                    executor.submit(() -> createUser(first));

            Future<CreationResult> secondFuture =
                    executor.submit(() -> createUser(second));

            return List.of(
                    firstFuture.get(90, TimeUnit.SECONDS),
                    secondFuture.get(90, TimeUnit.SECONDS)
            );

        } finally {

            executor.shutdownNow();

            assertThat(executor.awaitTermination(
                    30, TimeUnit.SECONDS))
                    .isTrue();
        }
    }

    private CreationResult createUser(
            CreateUserRequest request) {

        try {

            userService.createUser(request);

            return new CreationResult(request, true);

        } catch (BadRequestException ex) {

            assertThat(ex.getMessage())
                    .isEqualTo("Username or email already exists");

            return new CreationResult(request, false);
        }
    }

    private void assertSingleSuccessfulCreation(
            List<CreationResult> results) {

        long successCount = results.stream()
                .filter(CreationResult::created)
                .count();

        assertThat(successCount).isEqualTo(1);

        assertThat(userRepository.count())
                .isEqualTo(1);

        CreationResult winner = results.stream()
                .filter(CreationResult::created)
                .findFirst()
                .orElseThrow();

        User savedUser = userRepository
                .findById(winner.request().getUserName())
                .orElseThrow();

        assertThat(savedUser.getEmail())
                .isEqualTo(winner.request().getEmail());

        assertThat(savedUser.getFullName())
                .isEqualTo(winner.request().getFullName());
    }

    private CreateUserRequest createRequest(
            String username,
            String email,
            String fullName) {

        CreateUserRequest request =
                new CreateUserRequest();

        request.setUserName(username);
        request.setEmail(email);
        request.setPassword(RAW_PASSWORD);
        request.setFullName(fullName);
        request.setPhoneNumber("9876543210");
        request.setRole(Role.Investigator);
        request.setActive(Active.Enable);

        return request;
    }

    private record CreationResult(
            CreateUserRequest request,
            boolean created) {
    }
}