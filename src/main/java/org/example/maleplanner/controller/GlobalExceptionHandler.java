package org.example.maleplanner.controller;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

	@ExceptionHandler(IllegalArgumentException.class)
	public ResponseEntity<ErrorResponse> handleIllegalArgumentException(IllegalArgumentException e) {
		return ResponseEntity.status(HttpStatus.NOT_FOUND)
			.body(new ErrorResponse(e.getMessage()));
	}

	@ExceptionHandler(IllegalStateException.class)
	public ResponseEntity<ErrorResponse> handleIllegalStateException(IllegalStateException e) {
		return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
			.body(new ErrorResponse(e.getMessage()));
	}

	@ExceptionHandler(DataIntegrityViolationException.class)
	public ResponseEntity<ErrorResponse> handleDataIntegrityViolation(DataIntegrityViolationException e) {
		String message = e.getMessage();
		if (message != null && message.contains("MEAL_PLANS")) {
			return ResponseEntity.status(HttpStatus.CONFLICT)
				.body(new ErrorResponse("Неможливо видалити рецепт, оскільки він використовується в плані харчування. Спочатку видаліть рецепт з календаря."));
		}
		return ResponseEntity.status(HttpStatus.CONFLICT)
			.body(new ErrorResponse("Неможливо видалити рецепт через обмеження цілісності даних."));
	}

	@ExceptionHandler(Exception.class)
	public ResponseEntity<ErrorResponse> handleException(Exception e) {
		System.err.println("Unhandled exception: " + e.getMessage());
		e.printStackTrace();
		return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
			.body(new ErrorResponse("Внутрішня помилка сервера: " + e.getMessage()));
	}

	public record ErrorResponse(String message) {}
}

