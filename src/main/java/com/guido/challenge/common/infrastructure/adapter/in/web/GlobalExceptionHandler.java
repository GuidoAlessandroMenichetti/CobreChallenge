package com.guido.challenge.common.infrastructure.adapter.in.web;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.guido.challenge.common.domain.exception.ConflictException;
import com.guido.challenge.common.domain.exception.ResourceNotFoundException;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.ErrorResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.ValidationErrorResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.lang.reflect.Field;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(ResourceNotFoundException.class)
	public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(ex.getMessage()));
	}

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleIllegalArgument(IllegalArgumentException ex) {
		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(ex.getMessage()));
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
		String message = ex.getMostSpecificCause().getMessage();
		return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(message));
	}

	@ExceptionHandler(ConflictException.class)
	public ResponseEntity<ErrorResponse> handleConflict(ConflictException ex) {
		return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(ex.getMessage()));
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ValidationErrorResponse> handleValidationError(MethodArgumentNotValidException ex) {
		Object target = ex.getBindingResult().getTarget();

		var errors = ex.getBindingResult()
			.getFieldErrors()
			.stream()
			.map(fieldError -> new ValidationErrorResponse.FieldValidationError(
					resolveJsonFieldName(target, fieldError.getField()), fieldError.getDefaultMessage()))
			.toList();

		return ResponseEntity.status(HttpStatus.BAD_REQUEST)
			.body(new ValidationErrorResponse("Validation failed", errors));
	}

	private String resolveJsonFieldName(Object target, String javaFieldName) {
		if (target == null) {
			return javaFieldName;
		}

		try {
			Field field = target.getClass().getDeclaredField(javaFieldName);
			JsonProperty jsonProperty = field.getAnnotation(JsonProperty.class);
			return jsonProperty != null ? jsonProperty.value() : javaFieldName;
		}
		catch (NoSuchFieldException ex) {
			return javaFieldName;
		}
	}

}
