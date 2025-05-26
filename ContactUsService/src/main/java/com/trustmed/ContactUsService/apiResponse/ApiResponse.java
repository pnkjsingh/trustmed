package com.trustmed.ContactUsService.apiResponse;

import java.time.Instant;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ApiResponse<T> {
	
	private int statusCode;
	private String message;
	private Instant timestamp;
	private T data;

	public ApiResponse(int statusCode, String message, T data) {
		this.statusCode = statusCode;
		this.message = message;
		this.data = data;
		this.timestamp = Instant.now();
	}

//    // static factory method for convenience
//    public static <T> ApiResponse<T> of(int statusCode, String message, T data) {
//        return new ApiResponse<>(statusCode, message, Instant.now(), data);
//    }
    
}