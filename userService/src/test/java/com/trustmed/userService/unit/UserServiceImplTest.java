package com.trustmed.userService.unit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.*;

import java.sql.SQLException;
import java.time.Instant;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

import com.trustmed.userService.dto.CreateUserRequest;
import com.trustmed.userService.dto.UpdateUserRequest;
import com.trustmed.userService.entity.User;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.enums.Role;
import com.trustmed.userService.exception.BadRequestException;
import com.trustmed.userService.exception.NotFoundException;
import com.trustmed.userService.repository.UserInsertRepository;
import com.trustmed.userService.repository.UserRepository;
import com.trustmed.userService.service.impl.UserServiceImpl;
import com.trustmed.userService.service.impl.UserPasswordManagementService;

@ExtendWith(MockitoExtension.class)
class UserServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserInsertRepository userInsertRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @MockBean
    private UserPasswordManagementService passwordManagementService;

    @InjectMocks
    private UserServiceImpl userService;

    private static final String USERNAME = "investigator01";

    private static final String EMAIL =
            "investigator@example.com";

    private static final String RAW_PASSWORD =
            "TestPassword123";

    private static final String ENCODED_PASSWORD =
            "MOCK_ENCODED_PASSWORD";

    // TC-US-001
    @Test
    void shouldCreateUserWithEncodedPassword() {

        // Arrange
        CreateUserRequest request = createValidRequest();

        when(userRepository.existsById(USERNAME))
            .thenReturn(false);

        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.empty());

        when(passwordEncoder.encode(RAW_PASSWORD))
            .thenReturn(ENCODED_PASSWORD);

        when(userInsertRepository.insert(any(User.class)))
            .thenAnswer(invocation ->
                invocation.getArgument(0));

        // Act
        User savedUser = userService.createUser(request);

        // Assert
        assertThat(savedUser.getUserName())
            .isEqualTo(USERNAME);

        assertThat(savedUser.getEmail())
            .isEqualTo(EMAIL);

        assertThat(savedUser.getPassword())
            .isEqualTo(ENCODED_PASSWORD)
            .isNotEqualTo(RAW_PASSWORD);

        assertThat(savedUser.getRole())
            .isEqualTo(Role.Investigator);

        assertThat(savedUser.getActive())
            .isEqualTo(Active.Enable);

        assertThat(savedUser.getCreatedAt())
            .isNotNull();

        assertThat(savedUser.getUpdatedAt())
            .isEqualTo(savedUser.getCreatedAt());

        assertThat(savedUser.getLastLogin())
            .isNull();

        verify(passwordEncoder, times(1))
            .encode(RAW_PASSWORD);

        verify(userInsertRepository, times(1))
            .insert(savedUser);

        verify(userRepository, never())
            .save(any(User.class));
    }

    // TC-US-002
    @Test
    void shouldRejectDuplicateUsername() {

        CreateUserRequest request = createValidRequest();

        when(userRepository.existsById(USERNAME))
                .thenReturn(true);

        assertThatThrownBy(() ->
                userService.createUser(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Username already exists");

        verify(userRepository, never())
                .findByEmail(anyString());

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(passwordEncoder);

        verifyNoInteractions(userInsertRepository);
    }

    // TC-US-003
    @Test
    void shouldRejectDuplicateEmail() {

        CreateUserRequest request = createValidRequest();

        User existingUser = createExistingUser();

        when(userRepository.existsById(USERNAME))
                .thenReturn(false);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.of(existingUser));

        assertThatThrownBy(() ->
                userService.createUser(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Email already registered");

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(passwordEncoder);

        verifyNoInteractions(userInsertRepository);
    }

    // TC-US-004
    @Test
    void shouldRejectMissingUsername() {

        CreateUserRequest request = createValidRequest();

        request.setUserName(null);

        assertThatThrownBy(() ->
                userService.createUser(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Username is required");

        verifyNoInteractions(userRepository, passwordEncoder);

        verifyNoInteractions(userInsertRepository);
    }

    // TC-US-005
    @Test
    void shouldUpdateProfileWithoutChangingSensitiveFields() {

        // Arrange
        User existingUser = createExistingUser();

        Instant originalCreatedAt =
                existingUser.getCreatedAt();

        Instant originalUpdatedAt =
                existingUser.getUpdatedAt();

        UpdateUserRequest request = new UpdateUserRequest();

        request.setFullName("Updated Investigator");
        request.setPhoneNumber("9123456789");

        when(userRepository.findByUserNameForUpdate(USERNAME))
                .thenReturn(Optional.of(existingUser));

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        // Act
        User updatedUser =
                userService.updateUser(USERNAME, request);

        // Assert profile fields updated
        assertThat(updatedUser.getFullName())
                .isEqualTo("Updated Investigator");

        assertThat(updatedUser.getPhoneNumber())
                .isEqualTo("9123456789");

        // Verify sensitive fields remain unchanged
        assertThat(updatedUser.getUserName())
                .isEqualTo(USERNAME);

        assertThat(updatedUser.getEmail())
                .isEqualTo(EMAIL);

        assertThat(updatedUser.getPassword())
                .isEqualTo(ENCODED_PASSWORD);

        assertThat(updatedUser.getRole())
                .isEqualTo(Role.Investigator);

        assertThat(updatedUser.getActive())
                .isEqualTo(Active.Enable);

        assertThat(updatedUser.getCreatedAt())
                .isEqualTo(originalCreatedAt);

        assertThat(updatedUser.getUpdatedAt())
                .isAfter(originalUpdatedAt);

        verifyNoInteractions(passwordEncoder);

        verify(userRepository, times(1))
                .save(existingUser);
    }

    // TC-US-006
    @Test
    void shouldPreserveExistingFieldsDuringPartialUpdate() {

        User existingUser = createExistingUser();

        String originalPhoneNumber =
                existingUser.getPhoneNumber();

        UpdateUserRequest request = new UpdateUserRequest();

        request.setFullName("New Full Name");

        // Phone number intentionally omitted
        request.setPhoneNumber(null);

        when(userRepository.findByUserNameForUpdate(USERNAME))
                .thenReturn(Optional.of(existingUser));

        when(userRepository.save(any(User.class)))
                .thenAnswer(invocation ->
                        invocation.getArgument(0));

        User updatedUser =
                userService.updateUser(USERNAME, request);

        assertThat(updatedUser.getFullName())
                .isEqualTo("New Full Name");

        assertThat(updatedUser.getPhoneNumber())
                .isEqualTo(originalPhoneNumber);

        verifyNoInteractions(passwordEncoder);
    }

    // TC-US-007
    @Test
    void shouldRejectUpdateForNonexistentUser() {

        UpdateUserRequest request = new UpdateUserRequest();

        request.setFullName("Updated Name");

        when(userRepository.findByUserNameForUpdate(USERNAME))
                .thenReturn(Optional.empty());

        assertThatThrownBy(() ->
                userService.updateUser(USERNAME, request))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("User not found");

        verify(userRepository, never())
                .save(any(User.class));

        verifyNoInteractions(passwordEncoder);
    }

    // TC-US-008
    @Test
    void shouldStoreValidBCryptPasswordHash() {

        PasswordEncoder realEncoder = new BCryptPasswordEncoder(4);

        UserServiceImpl realService =
                new UserServiceImpl(
                        userRepository,
                        realEncoder,
                        userInsertRepository);

        CreateUserRequest request = createValidRequest();

        when(userRepository.existsById(USERNAME))
            .thenReturn(false);

        when(userRepository.findByEmail(EMAIL))
            .thenReturn(Optional.empty());

        when(userInsertRepository.insert(any(User.class)))
            .thenAnswer(invocation ->
                invocation.getArgument(0));

        User savedUser = realService.createUser(request);

        assertThat(savedUser.getPassword())
            .isNotEqualTo(RAW_PASSWORD);

        assertThat(realEncoder.matches(
            RAW_PASSWORD,
            savedUser.getPassword()))
            .isTrue();

        assertThat(realEncoder.matches(
            "WrongPassword123",
            savedUser.getPassword()))
            .isFalse();

        verify(userInsertRepository, times(1))
            .insert(savedUser);

        verify(userRepository, never())
            .save(any(User.class));
    }

    private CreateUserRequest createValidRequest() {

        CreateUserRequest request =
                new CreateUserRequest();

        request.setUserName(USERNAME);
        request.setEmail(EMAIL);
        request.setPassword(RAW_PASSWORD);
        request.setFullName("Test Investigator");
        request.setPhoneNumber("9876543210");
        request.setRole(Role.Investigator);
        request.setActive(Active.Enable);

        return request;
    }

    private User createExistingUser() {

        User user = new User();

        user.setUserName(USERNAME);
        user.setEmail(EMAIL);
        user.setPassword(ENCODED_PASSWORD);
        user.setFullName("Test Investigator");
        user.setPhoneNumber("9876543210");
        user.setRole(Role.Investigator);
        user.setActive(Active.Enable);

        user.setCreatedAt(
                Instant.parse("2026-12-28T10:00:00Z"));

        user.setUpdatedAt(
                Instant.parse("2026-12-29T10:00:00Z"));

        return user;
    }

    //Reject duplicate key during insertion
    @Test
    void shouldRejectDuplicateKeyDuringInsertion() {

        CreateUserRequest request = createValidRequest();

        when(userRepository.existsById(USERNAME))
                .thenReturn(false);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(RAW_PASSWORD))
                .thenReturn(ENCODED_PASSWORD);

        SQLException sqlException = new SQLException(
                "Simulated duplicate key",
                "23000",
                1062);

        when(userInsertRepository.insert(any(User.class)))
                .thenThrow(new DataIntegrityViolationException(
                        "Duplicate key",
                        sqlException));

        assertThatThrownBy(() ->
                userService.createUser(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Username or email already exists");

        verify(userInsertRepository, times(1))
                .insert(any(User.class));

        verify(userRepository, never())
                .save(any(User.class));
    }

    // Preserve unrelated database exceptions
    @Test
    void shouldNotMisclassifyOtherDatabaseExceptions() {

        CreateUserRequest request = createValidRequest();

        when(userRepository.existsById(USERNAME))
                .thenReturn(false);

        when(userRepository.findByEmail(EMAIL))
                .thenReturn(Optional.empty());

        when(passwordEncoder.encode(RAW_PASSWORD))
                .thenReturn(ENCODED_PASSWORD);

        SQLException sqlException = new SQLException(
                "Simulated NOT NULL violation",
                "23000",
                1048);

        DataIntegrityViolationException expectedException =
                new DataIntegrityViolationException(
                        "Constraint violation",
                        sqlException);

        when(userInsertRepository.insert(any(User.class)))
                .thenThrow(expectedException);

        assertThatThrownBy(() ->
                userService.createUser(request))
                .isSameAs(expectedException);

        verify(userRepository, never())
                .save(any(User.class));
    }

    // TC-UC-003 â€” Reject null email
    @Test
    void shouldRejectNullEmail() {

        CreateUserRequest request = createValidRequest();

        request.setEmail(null);

        assertThatThrownBy(() ->
                userService.createUser(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Email is required");

        verifyNoInteractions(
                userRepository,
                passwordEncoder,
                userInsertRepository);
    }

    // TC-UC-004 â€” Reject blank email
    @Test
    void shouldRejectBlankEmail() {

        CreateUserRequest request = createValidRequest();

        request.setEmail("   ");

        assertThatThrownBy(() ->
                userService.createUser(request))
                .isInstanceOf(BadRequestException.class)
                .hasMessage("Email is required");

        verifyNoInteractions(
                userRepository,
                passwordEncoder,
                userInsertRepository);
    }
}