package com.statestreet.car_reservation.validation;

import com.statestreet.car_reservation.models.CarInventory;
import com.statestreet.car_reservation.repositories.CarInventoryRepository;
import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.stereotype.Component;

import java.util.stream.Collectors;

@Component
public class CarTypeValidator implements ConstraintValidator<ValidCarType, String> {

    private final CarInventoryRepository carInventoryRepository;

    public CarTypeValidator(CarInventoryRepository carInventoryRepository) {
        this.carInventoryRepository = carInventoryRepository;
    }

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {

        if (carInventoryRepository.existsByType(value)) {
            return true;
        }

        String allowed = carInventoryRepository.findAll().stream()
                .map(CarInventory::getType)
                .sorted()
                .collect(Collectors.joining(", "));

        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate("must be one of: " + allowed)
                .addConstraintViolation();

        return false;
    }
}
