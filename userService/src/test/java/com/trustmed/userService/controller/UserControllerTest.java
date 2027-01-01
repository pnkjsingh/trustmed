package com.trustmed.userService.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import com.trustmed.userService.dto.ChangePasswordRequest;
import com.trustmed.userService.service.impl.UserPasswordManagementService;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import com.trustmed.userService.dto.CreateUserRequest;
import com.trustmed.userService.dto.UpdateUserRequest;
import com.trustmed.userService.entity.User;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.enums.Role;
import com.trustmed.userService.mapper.UserMapper;
import com.trustmed.userService.service.UserService;

import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;

import com.trustmed.userService.exception.BadRequestException;
import com.trustmed.userService.exception.NotFoundException;
import com.trustmed.userService.exception.UserAccountConflictException;
import com.trustmed.userService.service.impl.UserAccountLifecycleService;

@WebMvcTest(
    controllers = UserController.class,
    properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false"
    }
)
@AutoConfigureMockMvc(addFilters = false)
@Import(UserMapper.class)
class UserControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private ObjectMapper objectMapper;

	@MockBean
	private UserService userService;

	@MockBean
	private UserAccountLifecycleService lifecycleService;

	@MockBean
	private UserPasswordManagementService passwordManagementService;

	private User testUser;

	private static final String USERNAME = "investigator01";

	private static final String TEST_HASH = "MOCK_PASSWORD_HASH";

	private static final String VALID_CREATE_JSON = """
			{
			"userName": "investigator01",
			"password": "TestPassword123",
			"email": "investigator@example.com",
			"fullName": "Test Investigator",
			"phoneNumber": "9876543210",
			"role": "Investigator",
			"active": "Enable"
			}
			""";

	private static final String VALID_PASSWORD_CHANGE_JSON = """
			{
                "currentPassword": "OldPassword123",
                "newPassword": "NewPassword1234",
                "confirmPassword": "NewPassword1234"
            }
            """;

    @BeforeEach
    void setup() {

        testUser = new User();

        testUser.setUserName(USERNAME);
        testUser.setPassword(TEST_HASH);
        testUser.setEmail("investigator@example.com");
        testUser.setFullName("Test Investigator");
        testUser.setPhoneNumber("9876543210");
        testUser.setRole(Role.Investigator);
        testUser.setActive(Active.Enable);

        testUser.setCreatedAt(
                Instant.parse("2026-12-28T10:00:00Z"));

        testUser.setUpdatedAt(
                Instant.parse("2026-12-29T10:00:00Z"));
    }

    private Authentication adminAuthentication() {
        return new UsernamePasswordAuthenticationToken(
                "admin-test", null, List.of()
        );
    }

    // TC-API-001
    @Test
    void shouldCreateUserWithoutExposingPassword()
            throws Exception {

        when(userService.createUser(
                any(CreateUserRequest.class)))
                .thenReturn(testUser);

        ResultActions result = mockMvc.perform(
                post("/user/create")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(VALID_CREATE_JSON))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.statusCode").value(201));

        assertSafeUserResponse(result, "$.data");

        verify(userService, times(1))
                .createUser(any(CreateUserRequest.class));
    }

    // TC-API-002
    @Test
    void shouldReturnAllUsersWithoutExposingPasswords()
            throws Exception {

        when(userService.getAllUser())
                .thenReturn(List.of(testUser));

        ResultActions result = mockMvc.perform(
                get("/user/getAll"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.length()").value(1));

        assertSafeUserResponse(result, "$.data[0]");

        verify(userService).getAllUser();
    }

    // TC-API-003
    @Test
    void shouldReturnUserByUsernameWithoutExposingPassword()
            throws Exception {

        when(userService.getUserByUserName(USERNAME))
                .thenReturn(Optional.of(testUser));

        ResultActions result = mockMvc.perform(
                get("/user/get/{userName}", USERNAME)
                    .header("X-User-Name", "admin-test")
                    .header("X-User-Role", "Admin"))
                .andExpect(status().isOk());

        assertSafeUserResponse(result, "$.data");

        verify(userService)
                .getUserByUserName(USERNAME);
    }

    // TC-API-004
    @Test
    void shouldUpdateProfileWithoutExposingPassword()
            throws Exception {

        String updateJson = """
                {
                    "fullName": "Updated Investigator",
                    "phoneNumber": "9123456789"
                }
                """;

        testUser.setFullName("Updated Investigator");
        testUser.setPhoneNumber("9123456789");

        when(userService.updateUser(
                eq(USERNAME),
                any(UpdateUserRequest.class)))
                .thenReturn(testUser);

        ResultActions result = mockMvc.perform(
                put("/user/update/{userName}", USERNAME)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(updateJson))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.fullName")
                        .value("Updated Investigator"))
                .andExpect(jsonPath("$.data.phoneNumber")
                        .value("9123456789"));

        assertSafeUserResponse(result, "$.data");

        verify(userService).updateUser(
                eq(USERNAME),
                any(UpdateUserRequest.class));
    }

    // TC-API-005
    @Test
    void shouldReturnActiveUsersWithoutExposingPasswords()
            throws Exception {

        when(userService.getUsersByStatus(Active.Enable))
                .thenReturn(List.of(testUser));

        ResultActions result = mockMvc.perform(
                get("/user/getAll/active"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].active")
                        .value("Enable"));

        assertSafeUserResponse(result, "$.data[0]");

        verify(userService)
                .getUsersByStatus(Active.Enable);
    }

    // TC-API-006
    @Test
    void shouldReturnInactiveUsersWithoutExposingPasswords()
            throws Exception {

        testUser.setActive(Active.Disable);

        when(userService.getUsersByStatus(Active.Disable))
                .thenReturn(List.of(testUser));

        ResultActions result = mockMvc.perform(
                get("/user/getAll/inactive"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data[0].active")
                        .value("Disable"));

        assertSafeUserResponse(result, "$.data[0]");

        verify(userService)
                .getUsersByStatus(Active.Disable);
    }

    // TC-API-007
    @Test
    void shouldRejectInvalidEmail()
            throws Exception {

        ObjectNode request =
                (ObjectNode) objectMapper.readTree(VALID_CREATE_JSON);

        request.put("email", "invalid-email");

        mockMvc.perform(
                post("/user/create")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    // TC-API-008
    @Test
    void shouldRejectShortPassword()
            throws Exception {

        ObjectNode request =
                (ObjectNode) objectMapper.readTree(VALID_CREATE_JSON);

        request.put("password", "short");

        mockMvc.perform(
                post("/user/create")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    // TC-API-009
    @Test
    void shouldRejectClientSuppliedCreationTimestamp()
            throws Exception {

        ObjectNode request =
                (ObjectNode) objectMapper.readTree(VALID_CREATE_JSON);

        request.put("createdAt", "2020-01-01T00:00:00Z");

        mockMvc.perform(
                post("/user/create")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    // TC-API-010 to TC-API-013
    @ParameterizedTest(name = "Reject unsupported field: {0}")
    @ValueSource(strings = {
        "editorRole",
        "role",
        "password",
        "active"
    })
    void shouldRejectSensitiveFieldsInProfileUpdate(
            String field) throws Exception {

        ObjectNode request =
                objectMapper.createObjectNode();

        request.put("fullName", "Updated Investigator");
        request.put(field, "unexpected-value");

        mockMvc.perform(
                put("/user/update/{userName}", USERNAME)
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(userService);
    }

    // TC-API-014
    @Test
    void shouldReturn404ForNonexistentUser()
            throws Exception {

        when(userService.getUserByUserName(USERNAME))
                .thenReturn(Optional.empty());

        mockMvc.perform(
                get("/user/get/{userName}", USERNAME)
                    .header("X-User-Name", "admin-test")
                    .header("X-User-Role", "Admin"))
                .andExpect(status().isNotFound());

        verify(userService)
                .getUserByUserName(USERNAME);
    }

	 // TC-API-015
	 @Test
	 void shouldDisableUserInsteadOfPhysicalDeletion()
	         throws Exception {

	     mockMvc.perform(
	             delete("/user/delete/{userName}", USERNAME)
	                 .principal(adminAuthentication()))
	             .andExpect(status().isOk())
	             .andExpect(jsonPath("$.statusCode").value(200))
	             .andExpect(jsonPath("$.message")
	                     .value("User disabled successfully."));

	     verify(lifecycleService).changeAccountStatus(
	             USERNAME,
	             Active.Disable,
	             "admin-test",
	             null
	     );

	     verifyNoInteractions(userService);
	 }

	 // TC-API-016
	 @Test
	 void shouldEnableUserThroughLifecycleService()
	         throws Exception {

	     mockMvc.perform(
	             put("/user/{username}/enable", USERNAME)
	                 .principal(adminAuthentication()))
	             .andExpect(status().isOk())
	             .andExpect(jsonPath("$.data").value(USERNAME));

	     verify(lifecycleService).changeAccountStatus(
	             USERNAME,
	             Active.Enable,
	             "admin-test",
	             null
	     );
	 }

	 // TC-API-017
	 @Test
	 void shouldDisableUserThroughLifecycleService()
	         throws Exception {

	     mockMvc.perform(
	             put("/user/{username}/disable", USERNAME)
	                 .principal(adminAuthentication()))
	             .andExpect(status().isOk());

	     verify(lifecycleService).changeAccountStatus(
	             USERNAME,
	             Active.Disable,
	             "admin-test",
	             null
	     );
	 }

	 // TC-API-018
	 @Test
	 void shouldRejectUnauthenticatedStatusModification()
	         throws Exception {

	     mockMvc.perform(
	             put("/user/{username}/disable", USERNAME)
	                 .header("X-User-Name", "admin-test")
	                 .header("X-User-Role", "Admin"))
	             .andExpect(status().isUnauthorized());

	     verifyNoInteractions(lifecycleService);
	 }

	 // TC-API-019
	 @Test
	 void shouldReturn403ForForbiddenStatusModification()
	         throws Exception {

	     doThrow(new AccessDeniedException(
	             "Operation not permitted"))
	             .when(lifecycleService)
	             .changeAccountStatus(
	                     USERNAME,
	                     Active.Disable,
	                     "admin-test",
	                     null
	             );

	     mockMvc.perform(
	             put("/user/{username}/disable", USERNAME)
	                 .principal(adminAuthentication()))
	             .andExpect(status().isForbidden());
	 }

	 // TC-API-020
	 @Test
	 void shouldReturn404ForNonexistentTargetUser()
	         throws Exception {

	     doThrow(new NotFoundException("User not found"))
	             .when(lifecycleService)
	             .changeAccountStatus(
	                     USERNAME,
	                     Active.Disable,
	                     "admin-test",
	                     null
	             );

	     mockMvc.perform(
	             delete("/user/delete/{userName}", USERNAME)
	                 .principal(adminAuthentication()))
	             .andExpect(status().isNotFound());
	 }

	 // TC-API-021
	 @Test
	 void shouldReturn409ForAccountConflict()
	         throws Exception {

	     doThrow(new UserAccountConflictException(
	             "The last enabled Admin cannot be disabled"))
	             .when(lifecycleService)
	             .changeAccountStatus(
	                     USERNAME,
	                     Active.Disable,
	                     "admin-test",
	                     null
	             );

	     mockMvc.perform(
	             put("/user/{username}/disable", USERNAME)
	                 .principal(adminAuthentication()))
	             .andExpect(status().isConflict());
	 }

	 // TC-API-022
	 @Test
	 void shouldReturn400ForInvalidLifecycleRequest()
	         throws Exception {

	     doThrow(new BadRequestException("Invalid account status"))
	             .when(lifecycleService)
	             .changeAccountStatus(
	                     USERNAME,
	                     Active.Enable,
	                     "admin-test",
	                     null
	             );

	     mockMvc.perform(
	             put("/user/{username}/enable", USERNAME)
	                 .principal(adminAuthentication()))
	             .andExpect(status().isBadRequest());
	 }


	// TC-API-023 to TC-API-025
	@ParameterizedTest
	@ValueSource(strings = {
	    "admin-test",
	    "manager-test",
	    "investigator-test"
	})
	void shouldChangeOwnPassword(String actorUserName)
	        throws Exception {

	    Authentication authentication =
	            new UsernamePasswordAuthenticationToken(
	                    actorUserName,
	                    null,
	                    List.of()
	            );

	    mockMvc.perform(
	            put("/user/me/password")
	                .principal(authentication)
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(VALID_PASSWORD_CHANGE_JSON))

	            .andExpect(status().isOk())

	            .andExpect(jsonPath("$.statusCode")
	                    .value(200))

	            .andExpect(jsonPath("$.message")
	                    .value("Password changed successfully."))

	            .andExpect(jsonPath("$.currentPassword")
	                    .doesNotHaveJsonPath())

	            .andExpect(jsonPath("$.newPassword")
	                    .doesNotHaveJsonPath())

	            .andExpect(content().string(
	                    not(containsString("OldPassword123"))))

	            .andExpect(content().string(
	                    not(containsString("NewPassword1234"))));

	    verify(passwordManagementService)
	            .changePassword(
	                    eq(actorUserName),
	                    argThat(request ->
	                            "OldPassword123".equals(
	                                    request.getCurrentPassword())

	                            && "NewPassword1234".equals(
	                                    request.getNewPassword())

	                            && "NewPassword1234".equals(
	                                    request.getConfirmPassword())
	                    )
	            );
	}


	// TC-API-026
	@Test
	void shouldRejectUnauthenticatedPasswordChange()
	        throws Exception {

	    mockMvc.perform(
	            put("/user/me/password")
	                .header("X-User-Name", "admin-test")
	                .header("X-User-Role", "Admin")
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(VALID_PASSWORD_CHANGE_JSON))

	            .andExpect(status().isUnauthorized());

	    verifyNoInteractions(passwordManagementService);
	}


	// TC-API-027
	@Test
	void shouldRejectShortNewPassword()
	        throws Exception {

	    ObjectNode request = (ObjectNode)
	            objectMapper.readTree(
	                    VALID_PASSWORD_CHANGE_JSON);

	    request.put("newPassword", "Short123");

	    request.put("confirmPassword", "Short123");

	    mockMvc.perform(
	            put("/user/me/password")
	                .principal(adminAuthentication())
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	            .andExpect(status().isBadRequest());

	    verifyNoInteractions(passwordManagementService);
	}


	// TC-API-028
	@Test
	void shouldRejectPasswordConfirmationMismatch()
	        throws Exception {

	    ObjectNode request = (ObjectNode)
	            objectMapper.readTree(
	                    VALID_PASSWORD_CHANGE_JSON);

	    request.put("confirmPassword", "DifferentPassword123");

	    mockMvc.perform(
	            put("/user/me/password")
	                .principal(adminAuthentication())
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	            .andExpect(status().isBadRequest());

	    verifyNoInteractions(passwordManagementService);
	}


	// TC-API-029
	@Test
	void shouldRejectClientSuppliedTargetUsername()
	        throws Exception {

	    ObjectNode request = (ObjectNode)
	            objectMapper.readTree(
	                    VALID_PASSWORD_CHANGE_JSON);

	    request.put("userName", "another-user");

	    mockMvc.perform(
	            put("/user/me/password")
	                .principal(adminAuthentication())
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	            .andExpect(status().isBadRequest());

	    verifyNoInteractions(passwordManagementService);
	}


	// TC-API-030
	@Test
	void shouldReturn400ForIncorrectCurrentPassword()
	        throws Exception {

	    doThrow(new BadRequestException(
	            "Current password is incorrect"))

	            .when(passwordManagementService)

	            .changePassword(
	                    eq("admin-test"),
	                    any(ChangePasswordRequest.class));

	    mockMvc.perform(
	            put("/user/me/password")
	                .principal(adminAuthentication())
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(VALID_PASSWORD_CHANGE_JSON))

	            .andExpect(status().isBadRequest());
	}


	// TC-API-031
	@Test
	void shouldReturn403ForDisabledAccount()
	        throws Exception {

	    doThrow(new AccessDeniedException(
	            "Account is disabled"))

	            .when(passwordManagementService)

	            .changePassword(
	                    eq("admin-test"),
	                    any(ChangePasswordRequest.class));

	    mockMvc.perform(
	            put("/user/me/password")
	                .principal(adminAuthentication())
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(VALID_PASSWORD_CHANGE_JSON))

	            .andExpect(status().isForbidden());
	}


	// TC-API-032
	@Test
	void shouldRejectMissingConfirmationPassword()
	        throws Exception {

	    ObjectNode request = (ObjectNode)
	            objectMapper.readTree(
	                    VALID_PASSWORD_CHANGE_JSON);

	    request.remove("confirmPassword");

	    mockMvc.perform(
	            put("/user/me/password")
	                .principal(adminAuthentication())
	                .contentType(MediaType.APPLICATION_JSON)
	                .content(objectMapper.writeValueAsString(request)))

	            .andExpect(status().isBadRequest());

	    verifyNoInteractions(passwordManagementService);
	}

    private void assertSafeUserResponse(
            ResultActions result,
            String jsonPathPrefix) throws Exception {

        result
            .andExpect(jsonPath(
                    jsonPathPrefix + ".userName")
                    .value(USERNAME))

            .andExpect(jsonPath(
                    jsonPathPrefix + ".password")
                    .doesNotHaveJsonPath())

            .andExpect(jsonPath(
                    jsonPathPrefix + ".editorRole")
                    .doesNotHaveJsonPath())

            .andExpect(content().string(
                    not(containsString(TEST_HASH))));
    }
}