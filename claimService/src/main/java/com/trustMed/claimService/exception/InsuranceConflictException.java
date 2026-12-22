package com.trustMed.claimService.exception;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.CONFLICT)
public class InsuranceConflictException extends RuntimeException {

	public InsuranceConflictException(String message) {
		super(message);
	}
}