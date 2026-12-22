package com.trustMed.claimService.dto;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ApiResponse<T> {
	
	private int statusCode;
	private String message;
	private Instant timestamp;
	private T data;
	
	public ApiResponse(int statusCode, String message, T data) {
		this.statusCode=statusCode;
		this.message=message;
		this.timestamp = Instant.now();
		this.data=data;
	}
}
