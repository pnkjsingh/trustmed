package com.trustmed.authService.service;

import com.trustmed.authService.config.JwtService;
import com.trustmed.authService.dto.*;
import com.trustmed.authService.entity.User;
import com.trustmed.authService.repository.UserRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.*;
//import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
//import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthService {

	private final UserRepository userRepository;
	private final PasswordEncoder passwordEncoder;
	private final JwtService jwtService;
	private final AuthenticationManager authenticationManager;
	
	public AuthenticationResponse authenticate(AuthenticationRequest request) {
		authenticationManager.authenticate(
			new UsernamePasswordAuthenticationToken(request.getUserName(), request.getPassword())
		);
		User user = userRepository.findByUserName(request.getUserName())
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
		
		String token = jwtService.generateToken(user);
		return AuthenticationResponse.builder()
				.token(token)
				.build();
	}

	public AuthenticationResponse register(RegisterRequest request) {
		User user = User.builder()
				.userName(request.getUserName())
				.email(request.getEmail())
				.password(passwordEncoder.encode(request.getPassword()))
				.role(request.getRole())
				.build();
		userRepository.save(user);

		String token = jwtService.generateToken(user);
		return AuthenticationResponse.builder()
			.token(token)
			.build();
	}

/*	public AuthenticationResponse authenticate(AuthenticationRequest request) {
		try {
			authenticationManager.authenticate(
					new UsernamePasswordAuthenticationToken(
						request.getUserName(),
						request.getPassword()
					)
			);
		} catch (BadCredentialsException ex) {
			// The global handler will catch this!
			throw new BadCredentialsException("Invalid credentials");
			// TODO Auto-generated catch block
//			e.printStackTrace();
		}

		User user = userRepository.findByUserName(request.getUserName())
				.orElseThrow(() -> new UsernameNotFoundException("User not found"));
		
		String jwtToken = jwtService.generateToken(user);
		return new AuthenticationResponse(jwtToken);
	}
	*/
}
