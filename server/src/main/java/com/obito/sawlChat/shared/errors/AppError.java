package com.obito.sawlChat.shared.errors;

import org.springframework.http.HttpStatus;

public class AppError extends RuntimeException {

	public final HttpStatus status;

	public AppError(HttpStatus status, String message) {
		super(message);
		this.status = status;
	}

	public AppError(HttpStatus status, String message, Throwable cause) {
		super(message, cause);
		this.status = status;
	}
}