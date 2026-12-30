package com.trustmed.userService.service.impl;

import java.sql.SQLException;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

import org.springframework.dao.DataIntegrityViolationException;
//import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.trustmed.userService.dto.CreateUserRequest;
import com.trustmed.userService.dto.UpdateUserRequest;
import com.trustmed.userService.entity.User;
import com.trustmed.userService.enums.Active;
import com.trustmed.userService.exception.BadRequestException;
import com.trustmed.userService.exception.NotFoundException;
import com.trustmed.userService.repository.UserInsertRepository;
import com.trustmed.userService.repository.UserRepository;
import com.trustmed.userService.service.UserService;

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
	private final UserInsertRepository userInsertRepository;

	@Override
	@Transactional
	public User createUser(CreateUserRequest request) {

		if (request == null || request.getUserName() == null
				|| request.getUserName().isBlank()) {

			throw new BadRequestException("Username is required");
		}

		if (request.getEmail() == null || request.getEmail().isBlank()) {

			throw new BadRequestException("Email is required");
		}

		String userName = request.getUserName().trim();

		if (userRepository.existsById(userName)) {

			throw new BadRequestException("Username already exists");
		}

		if (userRepository.findByEmail(request.getEmail()).isPresent()) {

			throw new BadRequestException("Email already registered");
		}

		User user = new User();

		user.setUserName(userName);
		user.setEmail(request.getEmail());
		user.setFullName(request.getFullName());
		user.setPhoneNumber(request.getPhoneNumber());
		user.setRole(request.getRole());
		user.setActive(request.getActive());

		// Hash password using BCrypt
		user.setPassword(passwordEncoder.encode(request.getPassword()));

		Instant now = Instant.now();

		user.setCreatedAt(now);
		user.setUpdatedAt(now);

		try {
			return userInsertRepository.insert(user);

		} catch (DataIntegrityViolationException ex) {

			if (isDuplicateKey(ex)) {
				throw new BadRequestException("Username or email already exists");
			}

			throw ex;
		}
	}

	private boolean isDuplicateKey(Throwable exception) {
		Throwable cause = exception;
		while (cause != null) {
			if (cause instanceof SQLException sqlException
					&& sqlException.getErrorCode() == 1062) {

				return true;
			}
			cause = cause.getCause();
		}
		return false;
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

	@Override
	@Transactional
	public User updateUser(
			String userName,
			UpdateUserRequest request) {

		User existingUser = userRepository.findById(userName)
			.orElseThrow(() -> new NotFoundException(
				"User not found with username: " + userName));

		if (request.getFullName() != null) {
			existingUser.setFullName(
				request.getFullName());
		}

		if (request.getPhoneNumber() != null) {
			existingUser.setPhoneNumber(
				request.getPhoneNumber());
		}

		existingUser.setUpdatedAt(Instant.now());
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