package com.trustmed.userService.controller;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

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
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.trustmed.userService.apiResponse.ApiResponse;
import com.trustmed.userService.entity.User;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.exception.BadRequestException;
import com.trustmed.userService.exception.NotFoundException;
import com.trustmed.userService.service.UserService;

import jakarta.validation.Valid;

@CrossOrigin(origins = "http://localhost:5173")
@RestController
@RequestMapping("/user")
public class UserController {
	
	private UserService userService;
	
	@Autowired
	public UserController(UserService userService) {
		this.userService = userService;
	}
	
	private static final Logger logger = LoggerFactory.getLogger(UserController.class);

/*	@PostMapping("/create")
	public ResponseEntity<User> createUser(@RequestBody User user){
		User user1=userService.saveUser(user);
		return ResponseEntity.status(HttpStatus.CREATED).body(user1);
	}
*/
	@PostMapping("/create")
	public ResponseEntity<ApiResponse<User>> createUser(@Valid @RequestBody User user) {
		logger.info("Creating new user- ");
		try {
			User created = userService.createUser(user);
			logger.info("New user created successfully! ");
			return ResponseEntity.status(HttpStatus.CREATED).body(new ApiResponse<>(
					HttpStatus.CREATED.value(), "User created successfully", Instant.now(), created));
		} catch (BadRequestException e) {
			logger.error("Unable to create new User {}", e.getMessage());
			return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(
				HttpStatus.BAD_REQUEST.value(), e.getMessage(), Instant.now(), null));
		}
    }

/*	
	@GetMapping("/getAll")
	public ResponseEntity<List<User>> getAllUser(){
		List<User> userList=userService.getAllUser();
		return ResponseEntity.ok(userList);
	}
*/
	@GetMapping("/getAll")
	public ResponseEntity<ApiResponse<List<User>>> getAllUsers() {
		logger.info("fetching all users");
		List<User> users = userService.getAllUser();
		logger.info("User list fetched successfully! ");
		return ResponseEntity.ok(new ApiResponse<>(200, "User list fetched successfully", Instant.now(), users));
	}
	
/*
	@GetMapping("/get/{userName}")
	public ResponseEntity<Optional<User>> getById(@PathVariable String userName){
		Optional<User> user=userService.getUserByUserName(userName);
		return ResponseEntity.ok(user);
	}
*/

	@GetMapping("/get/{userName}")
	public ResponseEntity<ApiResponse<User>> getUserByUsername(@PathVariable String userName) {
	Optional<User> user = userService.getUserByUserName(userName);
	return user.map(value ->{
		logger.info("User found with username: {}", userName);
		return ResponseEntity.ok(new ApiResponse<>(200, "User found", Instant.now(), value));
		}).orElseThrow(() -> {
			logger.info("User not found with username: {}: {}", userName);
			return new NotFoundException("User not found with username: " + userName);
		});
	}

/*	@DeleteMapping("delete/{userName}")
	public ResponseEntity<String> deleteByUserName(@PathVariable String userName){
		Optional<User> user=userService.getUserByUserName(userName);
		
		if(user.isEmpty()) {
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body("User Name : " + userName + " not found.");
		}
		userService.deleteUser(userName);
		return ResponseEntity.ok("User: \""+userName+"\" deleted successfully.");
	}
*/
	@DeleteMapping("/delete/{userName}")
	public ResponseEntity<ApiResponse<?>> deleteUser(@PathVariable String userName) {
		
		try {
			logger.info("Request received to delete user with userName: {}", userName);
			userService.deleteUser(userName);
			logger.info("User deleted successfully with userName: {}", userName);
			return ResponseEntity.ok(new ApiResponse<>(200, "User deleted successfully! ", Instant.now(), null));
		} catch (Exception e) {
			ApiResponse<User> response = new ApiResponse<>(
					HttpStatus.INTERNAL_SERVER_ERROR.value(), "Unexpected error occurred during delete.", Instant.now(), null);
			logger.error("Unexpected error occurred during delete.", e.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
		}
	}
	  
/*
	@PutMapping("update/{userName}")
	public ResponseEntity<User> updateUser(@PathVariable String userName,@RequestBody User userDetails){
		Optional<User> user= userService.updateUser(userName, userDetails);
				
		return user.map(ResponseEntity::ok).orElseThrow(()-> new NotFoundException("User not found with userName: "+userName));
		
	}
*/
	@PutMapping("/update/{userName}")
	public ResponseEntity<ApiResponse<User>> updateUser(@PathVariable String userName, @Valid @RequestBody User updatedUser) {
		try {
			logger.info("Request received to update user with userName: {}", userName);
			User result = userService.updateUser(userName, updatedUser);
			logger.info("User updated successfully with userName: {}", userName);
			ApiResponse<User> response = new ApiResponse<>(HttpStatus.OK.value(), "User updated successfully", Instant.now(), result);
			return ResponseEntity.ok(response);
		} catch (NotFoundException ex) {
			ApiResponse<User> response = new ApiResponse<>( HttpStatus.NOT_FOUND.value(), ex.getMessage(), Instant.now(), null);
			logger.warn("user not found to update. ", ex.getMessage());
			return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
		} catch (Exception ex) {
			ApiResponse<User> response = new ApiResponse<>(
			HttpStatus.INTERNAL_SERVER_ERROR.value(), "Unexpected error occurred during update.", Instant.now(), null);
			logger.error("Unexpected error occurred during update.", ex.getMessage());
			return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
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
	public ResponseEntity<ApiResponse<List<User>>> getActiveUsers() {
		logger.info("fetching all active users");
		List<User> activeUsers = userService.getUsersByStatus(Active.Enable);
		logger.info("Active user list fetched successfully! ");
		return ResponseEntity.ok(new ApiResponse<>(200, "Active user list fetched successfully", Instant.now(), activeUsers));
	}

	@GetMapping("/getAll/inactive")
	public ResponseEntity<ApiResponse<List<User>>> getInactiveUsers() {
		logger.info("fetching all Inactive users");
		List<User> inactiveUsers = userService.getUsersByStatus(Active.Disable);
		logger.info("Inactive user list fetched successfully! ");
		return ResponseEntity.ok(new ApiResponse<>(200, "Inactive user list fetched successfully", Instant.now(), inactiveUsers));
	}
}