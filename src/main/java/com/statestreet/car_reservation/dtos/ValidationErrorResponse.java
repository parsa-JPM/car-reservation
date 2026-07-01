package com.statestreet.car_reservation.dtos;

import java.util.List;

public record ValidationErrorResponse(
        int status,
        String error,
        String message,
        List<FieldValidationError> errors
) {}
