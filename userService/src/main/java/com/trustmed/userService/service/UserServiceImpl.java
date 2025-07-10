package com.trustmed.userService.service;

import java.util.List;
import java.util.Optional;

//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.trustmed.userService.entity.User;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.exception.BadRequestException;
import com.trustmed.userService.exception.NotFoundException;
import com.trustmed.userService.repository.UserRepository;

import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;

@Service
@AllArgsConstructor
public class UserServiceImpl implements UserService{
	
//	@Autowired
//	private final UserRepository userRepository;
//	
//	@Autowired
//	private PasswordEncoder passwordEncoder;

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;

	@Override
	public User createUser(User user) {
		
		if(user==null|| user.getUserName()==null) {
			throw new BadRequestException("user or userName can't be null");
		}
		if(userRepository.existsById(user.getUserName())) {
			throw new BadRequestException("user already plesent with userName: "+user.getUserName());
		}
		if (userRepository.findByEmail(user.getEmail()).isPresent()) {
			throw new BadRequestException("Email already registered: " + user.getEmail());
		}
		
		// Encrypt password
		user.setPassword(passwordEncoder.encode(user.getPassword()));
		
		return userRepository.save(user);
	}

	public List<User> getAllUser() {
		return userRepository.findAll();
	}

	public Optional<User> getUserByUserName(String userName) {

		return userRepository.findById(userName);
//		return Optional.ofNullable(userRepository.findById(userName).orElseThrow(()->new NotFoundException("User Not Found with given userName:"+ userName)));
	}

	public void deleteUser(String userName) {
//		Optional<User> result=userRepository.findById(userName);
		if(!userRepository.existsById(userName)) {
			throw new NotFoundException("Did not found given userName: "+userName);
		}
		userRepository.deleteById(userName);
	}
	
/*
	public Optional<User> updateUser(String userName, User userDetails) {
		// TODO Auto-generated method stub
		if (userDetails == null || userName == null) {
			throw new BadRequestException("User details or User Name cannot be null");
		}
		return userRepository.findById(userName).map(user-> {
			user.setActive(userDetails.getActive());
			user.setPassword(userDetails.getPassword());
			user.setRole(userDetails.getRole());
			return userRepository.save(user);
		});
	}
*/
	
	@Override
	public User updateUser(String userName, User updatedUser) {
		if (updatedUser == null || userName == null) {
			throw new BadRequestException("User details or User Name cannot be null");
		}
		User existingUser = userRepository.findById(userName)
	    		.orElseThrow(() -> new NotFoundException("User not found with username: " + userName));

		// Restrict updates on userName and email
		updatedUser.setUserName(existingUser.getUserName());
		updatedUser.setEmail(existingUser.getEmail());
		updatedUser.setFullName(existingUser.getFullName());

	    // Only updatable fields
//		existingUser.setPassword(updatedUser.getPassword());
		// Encrypt the updated password before saving
		existingUser.setPassword(passwordEncoder.encode(updatedUser.getPassword()));
		existingUser.setRole(updatedUser.getRole());
		existingUser.setActive(updatedUser.getActive());
	    existingUser.setPhoneNumber(updatedUser.getPhoneNumber());
//	    existingUser.setProfilePicture(updatedUser.getProfilePicture());
	    return userRepository.save(existingUser);
	}
	
	@Transactional
	public void updateUserStatus(String username, Active status) {
		User user = userRepository.findById(username)
		        .orElseThrow(() -> new NotFoundException("User not found with username: " + username));
		user.setActive(status);
		userRepository.save(user);
	}
	
	public List<User> getUsersByStatus(Active status) {
	    return userRepository.findByActive(status);
	}
	
	@Override
	public List<String> getAllFullNames() {
	    return userRepository.findAllFullNames(); // or findByFullNameIsNotNull()
	}

}