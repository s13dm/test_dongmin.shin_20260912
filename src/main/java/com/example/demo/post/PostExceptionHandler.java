package com.example.demo.post;

import java.time.Instant;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class PostExceptionHandler {

	@ExceptionHandler(PostNotFoundException.class)
	public ResponseEntity<Map<String, Object>> handleNotFound(PostNotFoundException ex) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of(
				"timestamp", Instant.now().toString(),
				"status", HttpStatus.NOT_FOUND.value(),
				"error", HttpStatus.NOT_FOUND.getReasonPhrase(),
				"message", ex.getMessage()));
	}
}
