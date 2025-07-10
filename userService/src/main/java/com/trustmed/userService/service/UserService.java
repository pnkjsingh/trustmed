package com.trustmed.userService.service;

import java.util.List;
import java.util.Optional;

import com.trustmed.userService.entity.User;
import com.trustmed.userService.enums.Active;

public interface UserService {

	public User createUser(User user);

	public List<User> getAllUser();

	public Optional<User> getUserByUserName(String userName);

	public void deleteUser(String userName);

//	Optional<User> updateUser(String userName, User userDetails);
	public User updateUser(String userName, User userDetails);
	
    public void updateUserStatus(String username, Active status);

	public List<User> getUsersByStatus(Active status);
	
	List<String> getAllFullNames();

}