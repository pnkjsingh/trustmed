package com.trustmed.userService.mapper;

import java.util.List;

import org.springframework.stereotype.Component;

import com.trustmed.userService.dto.UserResponse;
import com.trustmed.userService.entity.User;

@Component
public class UserMapper {

	public UserResponse toResponse(User user) {

		return new UserResponse(
			user.getUserName(),
			user.getEmail(),
			user.getFullName(),
			user.getPhoneNumber(),
			user.getRole(),
			user.getActive(),
			user.getCreatedAt(),
			user.getUpdatedAt(),
			user.getLastLogin()
		);
	}

	public List<UserResponse> toResponseList(List<User> users) {

		return users.stream()
			.map(this::toResponse)
			.toList();
	}
}