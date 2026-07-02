package com.statestreet.car_reservation.repositories;

import com.statestreet.car_reservation.models.CarInventory;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;

import java.util.Optional;

public interface CarInventoryRepository extends JpaRepository<CarInventory, Long> {


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<CarInventory> findByType(String type);

    boolean existsByType(String type);
}
