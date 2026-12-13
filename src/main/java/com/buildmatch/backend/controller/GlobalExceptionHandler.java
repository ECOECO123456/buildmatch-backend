package com.buildmatch.backend.controller;

import com.google.firebase.auth.FirebaseAuthException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(FirebaseAuthException.class)
    public ResponseEntity<Map<String, String>> handleAuth(FirebaseAuthException e) {
        e.printStackTrace();
        String detail = e.getMessage() != null ? e.getMessage() : "Invalid token";
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .body(Map.of("message", detail));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleGeneral(Exception e) {
        e.printStackTrace();
        String message = e.getMessage() != null ? e.getMessage() : "Error";
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("message", message));
    }
}