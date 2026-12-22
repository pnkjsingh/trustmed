package com.trustMed.claimService.exception;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class CustomizedResponseEntityExceptionHandler extends ResponseEntityExceptionHandler{
	
	// 1. Handle resource not found exceptions
	@ExceptionHandler(NotFoundException.class)
	public ResponseEntity<ErrorDetails> handleNotFoundException(
			NotFoundException exception, 
			WebRequest request){
		ErrorDetails errorDetails=new ErrorDetails(
				HttpStatus.NOT_FOUND.value(),
				exception.getMessage(),
				request.getDescription(false)
				);
		return new ResponseEntity<>(
				errorDetails,
				HttpStatus.NOT_FOUND
			);
	}

//	@ExceptionHandler(NotFoundException.class)
//	public ResponseEntity<ErrorDetails> handleNotFoundException(NotFoundException exception, WebRequest request) throws Exception{
//		ErrorDetails errorDetails=new ErrorDetails(LocalDateTime.now(),
//				exception.getMessage(), request.getDescription(false));
//		return new ResponseEntity<>(errorDetails , HttpStatus.NOT_FOUND);
//	}
	
	// 2. Handle business validation exceptions
	@ExceptionHandler(BadRequestException.class)
	public ResponseEntity<ErrorDetails> handleBadRequestException(
			BadRequestException exception, WebRequest request) {

		ErrorDetails errorDetails = new ErrorDetails(
				HttpStatus.BAD_REQUEST.value(),
				exception.getMessage(),
				request.getDescription(false)
		);

		return new ResponseEntity<>(errorDetails,HttpStatus.BAD_REQUEST);
	}
	
//	@ExceptionHandler(BadRequestException.class)
//	public ResponseEntity<ErrorDetails> handleBadRequestException(BadRequestException exception, WebRequest request) throws Exception{
//		ErrorDetails errorDetails=new ErrorDetails(LocalDateTime.now(),
//				exception.getMessage(), request.getDescription(false));
//		return new ResponseEntity<>(errorDetails , HttpStatus.BAD_REQUEST);
//	}

	// 3. Handle duplicate claim exceptions
	@ExceptionHandler(DuplicateClaimException.class)
	public ResponseEntity<ErrorDetails> handleDuplicateClaimException(
			DuplicateClaimException exception, WebRequest request) {

		ErrorDetails errorDetails = new ErrorDetails(
				HttpStatus.CONFLICT.value(),
				exception.getMessage(),
				request.getDescription(false)
		);

		return new ResponseEntity<>(errorDetails,HttpStatus.CONFLICT);
	}
	
	// 4. Handle DTO validation exceptions
	@Override
	protected ResponseEntity<Object> handleMethodArgumentNotValid(
			MethodArgumentNotValidException exception,HttpHeaders headers,
			HttpStatusCode status,WebRequest request) {

		Map<String, List<String>> errors =
				new LinkedHashMap<>();

		for (ObjectError error :
			exception.getBindingResult().getAllErrors()) {

			String fieldName;

			if (error instanceof FieldError fieldError) {

				fieldName = fieldError.getField();

			} else {

				fieldName = "_global";
			}

			// Map custom DTO validation properties
			// to actual request field names

			if ("claimDateValid".equals(fieldName)) {
				fieldName = "claimDate";
			}

			if ("insuranceTypeValid".equals(fieldName)) {
				fieldName = "insuranceType";
			}

			String errorMessage =
					error.getDefaultMessage() != null
					? error.getDefaultMessage()
					: "Invalid value";

			errors.computeIfAbsent(
					fieldName,
					key -> new ArrayList<>()
				).add(errorMessage);
		}

		ErrorDetails errorDetails = new ErrorDetails(
				status.value(), "Validation failed",request.getDescription(false));

		errorDetails.setErrors(errors);

		return new ResponseEntity<>(errorDetails, headers, status);
	}

	 // 5. Handle malformed JSON and invalid field formats
	@Override
	protected ResponseEntity<Object> handleHttpMessageNotReadable(
			HttpMessageNotReadableException exception,
			HttpHeaders headers, HttpStatusCode status, WebRequest request) {

		ErrorDetails errorDetails = new ErrorDetails(
				status.value(),
				"Invalid request body or field format.",
				request.getDescription(false)
		);

		return new ResponseEntity<>(errorDetails, headers, status);
    }
	
	// 6. Handle unexpected exceptions
	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorDetails> handleAllExceptions(
			Exception exception, WebRequest request) {

		logger.error("Unexpected error while processing request", exception);

		ErrorDetails errorDetails = new ErrorDetails(
				HttpStatus.INTERNAL_SERVER_ERROR.value(),
				"An unexpected error occurred. Please try again later.",
				request.getDescription(false)
		);

		return new ResponseEntity<>(errorDetails, HttpStatus.INTERNAL_SERVER_ERROR);
	}
	
//	@ExceptionHandler(Exception.class)
//	public final ResponseEntity<ErrorDetails> handleAllExceptions(Exception ex, WebRequest request) throws Exception {
//		ErrorDetails errorDetails = new ErrorDetails(LocalDateTime.now(), 
//				ex.getMessage(), request.getDescription(false));
//		
//		return new ResponseEntity<>(errorDetails, HttpStatus.INTERNAL_SERVER_ERROR);
//		
//	}

	@ExceptionHandler(InsuranceConflictException.class)
	public ResponseEntity<ErrorDetails> handleInsuranceConflictException(
			InsuranceConflictException exception,
			WebRequest request) {

		ErrorDetails errorDetails = new ErrorDetails(
				HttpStatus.CONFLICT.value(),
				exception.getMessage(),
				request.getDescription(false)
		);

		return new ResponseEntity<>(
				errorDetails,
				HttpStatus.CONFLICT
		);
	}

	// Handle insurance creation retry exhaustion
	@ExceptionHandler(ConcurrentInsuranceCreationException.class)
	public ResponseEntity<ErrorDetails> handleConcurrentInsuranceCreationException(
			ConcurrentInsuranceCreationException exception,
			WebRequest request) {

		logger.warn("Insurance creation retries exhausted", exception);

		ErrorDetails errorDetails = new ErrorDetails(
				HttpStatus.SERVICE_UNAVAILABLE.value(),
				"Unable to process claim creation at this time. Please retry.",
				request.getDescription(false)
		);

		return new ResponseEntity<>(
				errorDetails,
				HttpStatus.SERVICE_UNAVAILABLE
		);
	}
}