package com.carrierpilot.exception;

import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
@RestControllerAdvice
public class GlobalExceptionHandler{
	@ExceptionHandler(EmailAlreadyExistsException.class)
 	public ResponseEntity<String> HandleEmailExists(EmailAlreadyExistsException ex) { //give 401 unauthorized access Invalid token.	
		return new ResponseEntity<>(ex.getMessage(),HttpStatus.CONFLICT);
	}
	@ExceptionHandler(RuntimeException.class)
	public ResponseEntity<String> handleRunTimeException(RuntimeException ex){ //403 forbidden have token but not given resources	.
		return new ResponseEntity<>(ex.getMessage(), HttpStatus.NOT_FOUND);
	}
	   @ExceptionHandler(MethodArgumentNotValidException.class)
	    public ResponseEntity<Map<String, String>> handleValidationErrors(MethodArgumentNotValidException ex) {
	        // Create a map to hold all field errors: { "email": "Email is required" }
	        Map<String, String> errors = new HashMap<>();
	        // Loop through each field that failed validation and collect the error message
	        ex.getBindingResult().getFieldErrors().forEach(error -> {
	            errors.put(error.getField(), error.getDefaultMessage());});
	        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST); // 400 Bad Request
	    }
	

}
