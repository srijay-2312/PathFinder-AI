package com.pathfinder.exception;

import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiException.class)
    ResponseEntity<?> handleApi(ApiException ex) { return ResponseEntity.status(ex.getStatus()).body(body(ex.getMessage())); }

    @ExceptionHandler(BadCredentialsException.class)
    ResponseEntity<?> handleCredentials() { return ResponseEntity.status(401).body(body("Invalid email or password.")); }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    ResponseEntity<?> handleValidation(MethodArgumentNotValidException ex) {
        Map<String,String> fields = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(error -> fields.putIfAbsent(error.getField(), error.getDefaultMessage()));
        Map<String,Object> response = body("Please correct the highlighted fields.");
        response.put("fields", fields);
        return ResponseEntity.badRequest().body(response);
    }

    @ExceptionHandler(Exception.class)
    ResponseEntity<?> handleUnexpected(Exception ex) {
        return ResponseEntity.internalServerError().body(body("Something went wrong. Please try again."));
    }

    private Map<String,Object> body(String message) {
        Map<String,Object> response = new LinkedHashMap<>();
        response.put("timestamp", Instant.now());
        response.put("message", message);
        return response;
    }
}
