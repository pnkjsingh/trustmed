package com.trustmed.DoctorQuestionnaireService.exception;

import java.time.Instant;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import com.trustmed.DoctorQuestionnaireService.apiResponse.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler{

	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<ApiResponse<Object>> handleBadRequest(BadRequestException ex) {
		ApiResponse<Object> response = new ApiResponse<>();
		response.setStatusCode(HttpStatus.BAD_REQUEST.value());
		response.setMessage(ex.getMessage());
		response.setTimestamp(Instant.now());
		response.setData(null);
		
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	}

	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<ApiResponse<Object>> handleNotFound(NotFoundException ex) {
		ApiResponse<Object> response = new ApiResponse<>();
		response.setStatusCode(HttpStatus.NOT_FOUND.value());
		response.setMessage(ex.getMessage());
		response.setTimestamp(Instant.now());
		response.setData(null);
		
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
	}

	@ExceptionHandler(DataAccessException.class)
	public ResponseEntity<ApiResponse<Object>> handleDatabaseException(DataAccessException ex) {
		ApiResponse<Object> response = new ApiResponse<>();
		response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		response.setMessage("Database error occurred while saving treating doctor.");
		response.setTimestamp(Instant.now());
		response.setData(null);
		return new ResponseEntity<>(response, HttpStatus.INTERNAL_SERVER_ERROR);
	 }
	
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Object>> handleGenericException(Exception ex) {
		ApiResponse<Object> response = new ApiResponse<>();
		response.setStatusCode(HttpStatus.INTERNAL_SERVER_ERROR.value());
		response.setMessage("An unexpected error occurred: " + ex.getMessage());
		response.setTimestamp(Instant.now());
		response.setData(null);
		
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
	}
	/*
	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<String>> handleValidationExceptions(MethodArgumentNotValidException ex) {
		String errorMessage = ex.getBindingResult().getFieldError().getDefaultMessage();
		ApiResponse<String> response = new ApiResponse<>();
		response.setStatusCode(HttpStatus.BAD_REQUEST.value());
		response.setMessage(errorMessage);
		response.setTimestamp(Instant.now());
		response.setData(null);
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
	}
	*/
	
	/*
	@ExceptionHandler(HttpMessageNotReadableException.class)
	public ResponseEntity<ApiResponse<Object>> handleInvalidJson(HttpMessageNotReadableException ex) {
		ApiResponse<Object> response = new ApiResponse<>();
		response.setStatusCode(HttpStatus.BAD_REQUEST.value());
		response.setMessage("Malformed JSON request.");
		response.setTimestamp(Instant.now());
		response.setData(null);
		return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
	}
	*/
	
//	@ExceptionHandler(NotFoundException.class)
//	public ResponseEntity<ErrorDetails> handleFileNotFoundException(NotFoundException exception,WebRequest request) throws Exception{
//		ErrorDetails errorDetails=new ErrorDetails(LocalDateTime.now() , exception.getMessage(),
//				request.getDescription(false));
//		return new ResponseEntity<>(errorDetails, HttpStatus.NOT_FOUND);
//		
//	}
//	@ExceptionHandler(BadRequestException.class)
//	public ResponseEntity<ErrorDetails> handleBadRequestException(BadRequestException exception, WebRequest request)throws Exception{
//		ErrorDetails errorDetails=new ErrorDetails(LocalDateTime.now(), exception.getMessage(), request.getDescription(false));
//		return new ResponseEntity<>(errorDetails, HttpStatus.BAD_REQUEST);
//
//	}
//	
//	@ExceptionHandler(Exception.class)
//	public final ResponseEntity<ErrorDetails> handleAllException(Exception exception, WebRequest request)throws Exception{
//		ErrorDetails errorDetails=new ErrorDetails(LocalDateTime.now(), exception.getMessage(), request.getDescription(false));
//		return new ResponseEntity<>(errorDetails, HttpStatus.INTERNAL_SERVER_ERROR);
//
//	}
}
