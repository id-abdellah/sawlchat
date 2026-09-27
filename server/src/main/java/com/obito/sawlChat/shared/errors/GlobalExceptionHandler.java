package com.obito.sawlChat.shared.errors;

import java.util.HashMap;
import java.util.Map;

import org.springframework.dao.DataAccessException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import com.obito.sawlChat.shared.dto.ApiResponse;

@RestControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(BadCredentialsException.class)
	public ResponseEntity<ApiResponse<Void>> badCredentials(BadCredentialsException e) {
		ApiResponse<Void> res = new ApiResponse<>(false, "Invalid credentials", null);
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(res);
	}

	@ExceptionHandler(MethodArgumentNotValidException.class)
	public ResponseEntity<ApiResponse<Map<String, String>>> handleValidation(
			MethodArgumentNotValidException ex) {

		Map<String, String> errors = new HashMap<>();

		ex.getBindingResult().getFieldErrors()
				.forEach(error -> errors.put(error.getField(), error.getDefaultMessage()));

		return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(
				new ApiResponse<>(false, "Validation failed", errors));
	}

	@ExceptionHandler(DataAccessException.class)
	public ResponseEntity<ApiResponse<Void>> dbExceptions(DataAccessException e) {
		ApiResponse<Void> error = new ApiResponse<Void>(false, e.getCause().getMessage(), null);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
	}

	@ExceptionHandler(AppError.class)
	public ResponseEntity<ApiResponse<Void>> appError(AppError e) {
		ApiResponse<Void> error = new ApiResponse<Void>(false, e.getMessage(), null);
		return ResponseEntity.status(e.status).body(error);
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ApiResponse<Void>> handleAll(Exception e) {
		ApiResponse<Void> error = new ApiResponse<Void>(false, e.getMessage(), null);
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(error);
	}
}
