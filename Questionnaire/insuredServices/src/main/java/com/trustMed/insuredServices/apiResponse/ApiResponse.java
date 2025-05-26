package com.trustMed.insuredServices.apiResponse;

import java.time.Instant;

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

	public int getStatusCode() {
		return statusCode;
	}

	public String getMessage() {
		return message;
	}

	public Instant getTimestamp() {
		return timestamp;
	}

	public T getData() {
		return data;
	}

	public void setStatusCode(int statusCode) {
		this.statusCode = statusCode;
	}

	public void setMessage(String message) {
		this.message = message;
	}

	public void setTimestamp(Instant timestamp) {
		this.timestamp = timestamp;
	}

	public void setData(T data) {
		this.data = data;
	}

}