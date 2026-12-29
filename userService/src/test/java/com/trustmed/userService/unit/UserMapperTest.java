package com.trustmed.userService.unit;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import com.trustmed.userService.dto.UserResponse;
import com.trustmed.userService.entity.User;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.enums.Role;
import com.trustmed.userService.mapper.UserMapper;

class UserMapperTest {

    private final UserMapper userMapper = new UserMapper();

    private final ObjectMapper objectMapper = new ObjectMapper().findAndRegisterModules();

    private static final String TEST_HASH = "TEST_PASSWORD_HASH";

    // TC-MAP-001
    @Test
    void shouldMapUserEntityToUserResponse() {

        User user = createTestUser();

        UserResponse response = userMapper.toResponse(user);

        assertThat(response.getUserName())
            .isEqualTo(user.getUserName());

        assertThat(response.getEmail())
            .isEqualTo(user.getEmail());

        assertThat(response.getFullName())
            .isEqualTo(user.getFullName());

        assertThat(response.getPhoneNumber())
            .isEqualTo(user.getPhoneNumber());

        assertThat(response.getRole())
            .isEqualTo(Role.Investigator);

        assertThat(response.getActive())
            .isEqualTo(Active.Enable);

        assertThat(response.getCreatedAt())
            .isEqualTo(user.getCreatedAt());

        assertThat(response.getUpdatedAt())
            .isEqualTo(user.getUpdatedAt());

        assertThat(response.getLastLogin())
            .isEqualTo(user.getLastLogin());
    }

    // TC-MAP-002
    @Test
    void shouldMapMultipleUsersToResponseList() {

        User firstUser = createTestUser();
        User secondUser = createTestUser();
        secondUser.setUserName("investigator02");

        List<UserResponse> responses =
            userMapper.toResponseList(
                List.of(firstUser, secondUser));

        assertThat(responses)
            .hasSize(2)
            .extracting(UserResponse::getUserName)
            .containsExactly("investigator01", "investigator02");
    }

    // TC-MAP-003
    @Test
    void shouldReturnEmptyListWhenNoUsersExist() {

        List<UserResponse> responses =
            userMapper.toResponseList(List.of());

        assertThat(responses).isEmpty();
    }

    // TC-MAP-004
    @Test
    void shouldNeverExposePasswordInResponseJson() throws Exception {

        User user = createTestUser();
        UserResponse response =
                userMapper.toResponse(user);

        String json = objectMapper.writeValueAsString(response);

        JsonNode node = objectMapper.readTree(json);

        assertThat(node.has("password")).isFalse();
        assertThat(node.has("editorRole")).isFalse();
        assertThat(json).doesNotContain(TEST_HASH);
        assertThat(node.get("userName").asText())
            .isEqualTo("investigator01");
    }

    // TC-MAP-005
    @Test
    void shouldNotExposePasswordWhenSerializingUserEntity() throws Exception {
        User user = createTestUser();

        String json = objectMapper.writeValueAsString(user);
        JsonNode node = objectMapper.readTree(json);

        assertThat(node.has("password")).isFalse();
        assertThat(json).doesNotContain(TEST_HASH);
    }

    // TC-MAP-006
    @Test
    void shouldNotExposePasswordInEntityToString() {

        User user = createTestUser();

        assertThat(user.toString())
            .doesNotContain(TEST_HASH);
    }

    private User createTestUser() {

        User user = new User();
        user.setUserName("investigator01");
        user.setPassword(TEST_HASH);
        user.setEmail("investigator@example.com");
        user.setFullName("Test Investigator");
        user.setPhoneNumber("9876543210");
        user.setRole(Role.Investigator);
        user.setActive(Active.Enable);

        user.setCreatedAt(Instant.parse("2026-12-28T10:00:00Z"));
        user.setUpdatedAt(Instant.parse("2026-12-29T10:00:00Z"));
        user.setLastLogin(Instant.parse("2026-12-30T00:00:00Z"));

        return user;
    }
}