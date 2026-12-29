package com.trustmed.userService.controller;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.mockito.Mockito.*;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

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

    private User testUser;

    private static final String USERNAME =
            "investigator01";

    private static final String TEST_HASH =
            "MOCK_PASSWORD_HASH";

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