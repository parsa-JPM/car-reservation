package com.statestreet.car_reservation.controllers;

import com.statestreet.car_reservation.dtos.ErrorResponse;
import com.statestreet.car_reservation.dtos.FieldValidationError;
import com.statestreet.car_reservation.dtos.ValidationErrorResponse;
import com.statestreet.car_reservation.exceptions.NoCarAvailableException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidation(MethodArgumentNotValidException ex) {
        List<FieldValidationError> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(e -> new FieldValidationError(e.getField(), e.getDefaultMessage()))
                .toList();

        ValidationErrorResponse body = new ValidationErrorResponse(
                HttpStatus.BAD_REQUEST.value(),
                HttpStatus.BAD_REQUEST.getReasonPhrase(),
                "Validation Failed",
                errors
        );

        return ResponseEntity.badRequest().body(body);
    }

    @ExceptionHandler(NoCarAvailableException.class)
    public ResponseEntity<ErrorResponse> handleNoCarAvailable(NoCarAvailableException ex) {
        ErrorResponse body = new ErrorResponse(
                HttpStatus.CONFLICT.value(),
                HttpStatus.CONFLICT.getReasonPhrase(),
                ex.getMessage()
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(body);
    }
}
