package com.trustmed.authService.service;

import com.trustmed.authService.config.JwtService;
import com.trustmed.authService.dto.*;
import com.trustmed.authService.entity.User;
import com.trustmed.authService.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
//import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository userRepository;
	private final JwtService jwtService;
	private final AuthenticationManager authenticationManager;

	public AuthenticationResponse authenticate(AuthenticationRequest request) {
		authenticationManager.authenticate(
				new UsernamePasswordAuthenticationToken(
					request.getUserName(),
					request.getPassword()
				)
		);

		User user = userRepository.findByUserName(request.getUserName())
				.orElseThrow(() -> new RuntimeException("User not found"));
		
		String jwtToken = jwtService.generateToken(user);
		return new AuthenticationResponse(jwtToken);
	}
	
}
