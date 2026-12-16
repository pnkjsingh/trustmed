package com.trustMed.claimService.exception;

import java.time.Instant;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

import com.fasterxml.jackson.annotation.JsonInclude;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class ErrorDetails {
	
	private int statusCode;
	
	private Instant timestamp;
	
	private String message;
	
	private String details;
	
	private Map<String, List<String>> errors;
	
	public ErrorDetails(
			int statusCode, 
			String message,
			String details) {
		
		this.statusCode=statusCode;
		this.message=message;
		this.timestamp=Instant.now();
		this.details=details;
	}
}