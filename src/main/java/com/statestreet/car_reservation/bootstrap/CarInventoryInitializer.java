package com.statestreet.car_reservation.bootstrap;

import com.statestreet.car_reservation.models.CarInventory;
import com.statestreet.car_reservation.repositories.CarInventoryRepository;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;


@Component
public class CarInventoryInitializer implements ApplicationRunner {

    private final CarInventoryRepository carInventoryRepository;

    public CarInventoryInitializer(CarInventoryRepository carInventoryRepository) {
        this.carInventoryRepository = carInventoryRepository;
    }

    @Override
    public void run(ApplicationArguments args) {
        seed("SEDAN", 5);
        seed("SUV", 3);
        seed("VAN", 2);
    }

    private void seed(String type, int totalCars) {
        if (!carInventoryRepository.existsByType(type)) {
            carInventoryRepository.save(new CarInventory(type, totalCars));
        }
    }
}
