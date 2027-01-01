package com.trustmed.userService.security;

import static org.assertj.core.api.Assertions.assertThat;

import static org.mockito.Mockito.verifyNoInteractions;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.util.stream.Stream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpMethod;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;

import com.trustmed.userService.controller.UserController;
import com.trustmed.userService.mapper.UserMapper;
import com.trustmed.userService.service.UserService;
import com.trustmed.userService.service.impl.UserAccountLifecycleService;
import com.trustmed.userService.service.impl.UserPasswordManagementService;

@WebMvcTest(
    controllers = UserController.class,
    properties = {
        "spring.cloud.config.enabled=false",
        "eureka.client.enabled=false",
        "spring.cloud.discovery.enabled=false"
    }
)
@AutoConfigureMockMvc(addFilters = true)
@Import({
    SecurityConfig.class,
    UserMapper.class
})
class UserSecurityConfigTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private UserService userService;

	@MockBean
	private UserAccountLifecycleService lifecycleService;

	@MockBean
	private UserPasswordManagementService passwordManagementService;

	static Stream<Arguments> protectedEndpoints() {

		return Stream.of(

			Arguments.of("POST", "/user/create"),
			Arguments.of("GET", "/user/getAll"),
			Arguments.of("GET", "/user/get/investigator01"),
			Arguments.of("PUT", "/user/update/investigator01"),
			Arguments.of("DELETE", "/user/delete/investigator01"),
			Arguments.of("PUT", "/user/investigator01/enable"),
			Arguments.of("PUT", "/user/investigator01/disable"),
			Arguments.of("GET", "/user/getAll/active"),
			Arguments.of("GET", "/user/getAll/inactive"),
			Arguments.of("GET", "/user/getAll/fullNames")
		);
	}

	// TC-SEC-CFG-001 to TC-SEC-CFG-010
	@ParameterizedTest(name = "Reject anonymous request: {0} {1}")
	@MethodSource("protectedEndpoints")
	void shouldRejectAnonymousAccess(String method, String endpoint) throws Exception {

		mockMvc.perform(
			request(HttpMethod.valueOf(method), endpoint))
			.andExpect(result ->
				assertThat(
					result.getResponse().getStatus())
					.isIn(401, 403));
	}

	// TC-SEC-CFG-011 to TC-SEC-CFG-020
	@ParameterizedTest(name = "Reject authenticated Admin: {0} {1}")
	@MethodSource("protectedEndpoints")
	void shouldRejectAuthenticatedAdminDuringTemporaryLockdown(
			String method, String endpoint) throws Exception {

		mockMvc.perform(
			request(HttpMethod.valueOf(method), endpoint)
				.with(user("admin-test")
					.authorities(new SimpleGrantedAuthority("Admin"))
				))
		.andExpect(status().isForbidden());
    }

	// TC-SEC-CFG-021
	@Test
	void shouldRejectForgedAdminHeaders() throws Exception {
		mockMvc.perform(
				get("/user/get/investigator01")
				.header("X-User-Name", "admin-test")
				.header("X-User-Role", "Admin"))
		.andExpect(result ->
			assertThat(
				result.getResponse().getStatus())
				.isIn(401, 403));
	}

	// TC-SEC-CFG-022
	@Test
	void shouldRejectInvalidBearerToken() throws Exception {
		mockMvc.perform(
			get("/user/getAll")
				.header("Authorization","Bearer invalid-test-token"))
				.andExpect(result ->
					assertThat(result.getResponse().getStatus())
					.isIn(401, 403));
	}

	@AfterEach
	void verifyBusinessLogicWasNotExecuted() {
		verifyNoInteractions(userService);
	}
}