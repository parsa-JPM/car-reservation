package com.statestreet.car_reservation.validation;

import com.statestreet.car_reservation.models.CarType;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

import java.util.Arrays;
import java.util.stream.Collectors;

public class CarTypeValidator implements ConstraintValidator<ValidCarType, String> {

    private static final String ALLOWED = Arrays.stream(CarType.values())
            .map(Enum::name)
            .collect(Collectors.joining(", "));

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }

        boolean valid = Arrays.stream(CarType.values())
                .anyMatch(type -> type.name().equals(value));

        if (!valid) {
            context.disableDefaultConstraintViolation();
            context.buildConstraintViolationWithTemplate("must be one of: " + ALLOWED)
                    .addConstraintViolation();
        }

        return valid;
    }
}
