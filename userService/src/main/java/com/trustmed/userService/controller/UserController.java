package com.trustmed.userService.controller;

import java.time.Instant;
import java.util.List;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trustmed.userService.apiResponse.ApiResponse;
import com.trustmed.userService.dto.UserResponse;
import com.trustmed.userService.entity.User;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.exception.BadRequestException;
import com.trustmed.userService.exception.NotFoundException;
import com.trustmed.userService.mapper.UserMapper;
import com.trustmed.userService.service.UserService;

import jakarta.validation.Valid;

import com.trustmed.userService.dto.CreateUserRequest;
import com.trustmed.userService.dto.UpdateUserRequest;

@CrossOrigin(origins = "http://localhost:5173") //commented Since Apigateway handling it.
@RestController
@RequestMapping("/user")
public class UserController {

	private final UserService userService;
	private final UserMapper userMapper;

	@Autowired
	public UserController(
			UserService userService,
			UserMapper userMapper) {
		this.userService = userService;
		this.userMapper = userMapper;
	}
	
	private static final Logger logger = LoggerFactory.getLogger(UserController.class);

	@PostMapping("/create")
	public ResponseEntity<ApiResponse<UserResponse>> createUser(
			@Valid @RequestBody CreateUserRequest request) {

		logger.info("Creating new user");

		try {
			User created = userService.createUser(request);
			UserResponse response = userMapper.toResponse(created);

			logger.info("New user created successfully");

			return ResponseEntity.status(HttpStatus.CREATED)
					.body(new ApiResponse<>(
							HttpStatus.CREATED.value(),
							"User created successfully",
							Instant.now(), response));

		} catch (BadRequestException e) {

			logger.error("Unable to create new user");

			return ResponseEntity.status(HttpStatus.BAD_REQUEST)
					.body(new ApiResponse<>(
							HttpStatus.BAD_REQUEST.value(),
							e.getMessage(), Instant.now(), null));
		}
	}

	@GetMapping("/getAll")
	public ResponseEntity<ApiResponse<List<UserResponse>>> getAllUsers() {

		logger.info("Fetching all users");

		List<User> users = userService.getAllUser();
		List<UserResponse> response = userMapper.toResponseList(users);

		return ResponseEntity.ok(new ApiResponse<>(
				200, "User list fetched successfully",
				Instant.now(), response));
	}

	@GetMapping("/get/{userName}")
	public ResponseEntity<ApiResponse<UserResponse>> getUserByUsername(
			@PathVariable String userName,
			@RequestHeader("X-User-Name") String loggedInUser,
			@RequestHeader("X-User-Role") String role) {

		User user = userService.getUserByUserName(userName)
				.orElseThrow(() -> new NotFoundException(
					"User not found with username: " + userName));

		UserResponse response = userMapper.toResponse(user);

		return ResponseEntity.ok(new ApiResponse<>(
				200, "User found", Instant.now(), response));
	}

	@DeleteMapping("/delete/{userName}")
	public ResponseEntity<ApiResponse<?>> deleteUser(@PathVariable String userName) {
		
		try {
			logger.info("Request received to delete user with userName: {}", userName);
			userService.deleteUser(userName);
			logger.info("User deleted successfully with userName: {}", userName);
			return ResponseEntity.ok(new ApiResponse<>(200, "User deleted successfully! ", Instant.now(), null));
		} catch (Exception e) {
			ApiResponse<Void> response = new ApiResponse<>(
					HttpStatus.INTERNAL_SERVER_ERROR.value(), "Unexpected error occurred during delete.", Instant.now(), null);
			logger.error("Unexpected error occurred during delete.", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PutMapping("/update/{userName}")
	public ResponseEntity<ApiResponse<UserResponse>> updateUser(
	        @PathVariable String userName,
	        @Valid @RequestBody UpdateUserRequest request) {

		try {
			logger.info("Request received to update user: {}", userName);

			User result = userService.updateUser(userName, request);

			UserResponse response = userMapper.toResponse(result);

			logger.info("User updated successfully: {}", userName);

			return ResponseEntity.ok(new ApiResponse<>(
					HttpStatus.OK.value(), "User updated successfully",
					Instant.now(), response));

		} catch (NotFoundException ex) {

			return ResponseEntity.status(HttpStatus.NOT_FOUND)
					.body(new ApiResponse<>(
							HttpStatus.NOT_FOUND.value(),
							ex.getMessage(), Instant.now(), null));

		} catch (Exception ex) {

			logger.error("Unexpected error occurred during user update");

			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
					.body(new ApiResponse<>(
							HttpStatus.INTERNAL_SERVER_ERROR.value(),
							"Unexpected error occurred during update.",
							Instant.now(), null));
		}
	}
	
	@PutMapping("/{username}/enable")
	public ResponseEntity<ApiResponse<String>> enableUser(@PathVariable String username) {
		try {
			userService.updateUserStatus(username, Active.Enable);
			ApiResponse<String> response = new ApiResponse<>();
			response.setStatusCode(200);
			response.setMessage("User enabled successfully.");
			response.setTimestamp(Instant.now());
			response.setData(username);
			return ResponseEntity.ok(response);
		} catch (NotFoundException ex) {
			ApiResponse<String> response = new ApiResponse<>( HttpStatus.NOT_FOUND.value(), ex.getMessage(), Instant.now(), null);
			logger.warn("user not found to update. ", ex.getMessage());
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
		} catch (Exception ex) {
			ApiResponse<String> response = new ApiResponse<>(
			HttpStatus.INTERNAL_SERVER_ERROR.value(), "Unexpected error occurred during update.", Instant.now(), null);
			logger.error("Unexpected error occurred during update.", ex.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@PutMapping("/{username}/disable")
	public ResponseEntity<ApiResponse<String>> disableUser(@PathVariable String username) {
		try {
			userService.updateUserStatus(username, Active.Disable);
			ApiResponse<String> response = new ApiResponse<>();
			response.setStatusCode(200);
			response.setMessage("User disabled successfully.");
			response.setTimestamp(Instant.now());
			response.setData(username);
			return ResponseEntity.ok(response);
		} catch (NotFoundException ex) {
			ApiResponse<String> response = new ApiResponse<>( HttpStatus.NOT_FOUND.value(), ex.getMessage(), Instant.now(), null);
			logger.warn("user not found to update. ", ex.getMessage());
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
		} catch (Exception ex) {
			ApiResponse<String> response = new ApiResponse<>(
			HttpStatus.INTERNAL_SERVER_ERROR.value(), "Unexpected error occurred during update.", Instant.now(), null);
			logger.error("Unexpected error occurred during update.", ex.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}

	@GetMapping("/getAll/active")
	public ResponseEntity<ApiResponse<List<UserResponse>>> getActiveUsers() {

		List<User> activeUsers = userService.getUsersByStatus(Active.Enable);

		List<UserResponse> response = userMapper.toResponseList(activeUsers);

		return ResponseEntity.ok(new ApiResponse<>(
				200, "Active user list fetched successfully",
				Instant.now(), response));
	}

	@GetMapping("/getAll/inactive")
	public ResponseEntity<ApiResponse<List<UserResponse>>> getInactiveUsers() {

		List<User> inactiveUsers = userService.getUsersByStatus(Active.Disable);

		List<UserResponse> response = userMapper.toResponseList(inactiveUsers);

		return ResponseEntity.ok(new ApiResponse<>(
				200,
				"Inactive user list fetched successfully",
				Instant.now(),
				response));
	}

	@GetMapping("/getAll/fullNames")
	public ResponseEntity<ApiResponse<List<String>>> getAllFullNames() {
		List<String> names = userService.getAllFullNames();
		return ResponseEntity.ok(new ApiResponse<>(200, "Full names fetched successfully", Instant.now(), names));
	}

}