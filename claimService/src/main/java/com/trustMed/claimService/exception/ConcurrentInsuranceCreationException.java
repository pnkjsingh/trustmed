package com.trustMed.claimService.exception;

public class ConcurrentInsuranceCreationException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public ConcurrentInsuranceCreationException(String message, Throwable cause) {

		super(message, cause);
	}
}