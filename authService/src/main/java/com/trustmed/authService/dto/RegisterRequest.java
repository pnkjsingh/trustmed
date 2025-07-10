package com.trustmed.authService.dto;

import com.trustmed.authService.enums.Role;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class RegisterRequest {
	private String userName;
	private String email;
	private String password;
	private Role role;
}