package com.example.devplanner.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public enum ErrorCode {
	EMAIL_ALREADY_EXISTS(HttpStatus.CONFLICT, "Email already exists"),
	INVALID_CREDENTIALS(HttpStatus.UNAUTHORIZED, "Invalid email or password"),
	INVALID_TOKEN(HttpStatus.UNAUTHORIZED, "Invalid token");
	
	private final HttpStatus status;
	private final String message;
	
	ErrorCode(HttpStatus status, String message) {
		this.status = status;
		this.message = message;
	}
}
