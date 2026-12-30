package com.trustmed.userService.service;

import java.util.List;
import java.util.Optional;

import com.trustmed.userService.dto.CreateUserRequest;
import com.trustmed.userService.dto.UpdateUserRequest;
import com.trustmed.userService.entity.User;
import com.trustmed.userService.enums.Active;

public interface UserService {

	User createUser(CreateUserRequest  request);

	List<User> getAllUser();

	Optional<User> getUserByUserName(String userName);

	User updateUser(String userName, UpdateUserRequest  request);

	List<User> getUsersByStatus(Active status);
	
	List<String> getAllFullNames();

}