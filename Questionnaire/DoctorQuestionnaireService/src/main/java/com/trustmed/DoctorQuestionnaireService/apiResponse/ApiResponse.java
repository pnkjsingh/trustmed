package com.trustmed.DoctorQuestionnaireService.apiResponse;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor

public class ApiResponse<T> {
	
	private int statusCode;
	private String message;
	private Instant timestamp;
	private T data;

	public ApiResponse() {
		this.timestamp = Instant.now();
	}

	public ApiResponse(int statusCode, String message, T data) {
		this.statusCode = statusCode;
		this.message = message;
		this.data = data;
		this.timestamp = Instant.now();
	}

}