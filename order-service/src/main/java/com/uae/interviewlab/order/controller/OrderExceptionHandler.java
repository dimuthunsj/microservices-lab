package com.uae.interviewlab.order.controller;

import com.uae.interviewlab.order.dto.ApiErrorResponse;
import com.uae.interviewlab.order.exception.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.http.converter.HttpMessageNotReadableException;

@RestControllerAdvice
public class OrderExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiErrorResponse> validation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream().findFirst()
                .map(error -> error.getDefaultMessage()).orElse("Request validation failed");
        return error(HttpStatus.BAD_REQUEST, message);
    }
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiErrorResponse> unreadable() {
        return error(HttpStatus.BAD_REQUEST, "Request body is missing or contains invalid JSON");
    }
    @ExceptionHandler(ProductNotFoundException.class)
    public ResponseEntity<ApiErrorResponse> notFound(ProductNotFoundException ex) {
        return error(HttpStatus.NOT_FOUND, ex.getMessage());
    }
    @ExceptionHandler({ProductUnavailableException.class, InsufficientInventoryException.class})
    public ResponseEntity<ApiErrorResponse> conflict(RuntimeException ex) {
        return error(HttpStatus.CONFLICT, ex.getMessage());
    }
    @ExceptionHandler(InventoryServiceUnavailableException.class)
    public ResponseEntity<ApiErrorResponse> downstreamUnavailable() {
        return error(HttpStatus.SERVICE_UNAVAILABLE,
                "Inventory service is temporarily unavailable; please retry the order");
    }
    private ResponseEntity<ApiErrorResponse> error(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(new ApiErrorResponse(message));
    }
}