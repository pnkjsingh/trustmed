package com.trustmed.userService.exception;

public class UserAccountConflictException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public UserAccountConflictException(String message) {
		super(message);
	}
}