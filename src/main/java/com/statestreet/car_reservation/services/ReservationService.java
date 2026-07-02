package com.statestreet.car_reservation.services;

import com.statestreet.car_reservation.dtos.CreateReservationRequest;
import com.statestreet.car_reservation.exceptions.NoCarAvailableException;
import com.statestreet.car_reservation.models.CarInventory;
import com.statestreet.car_reservation.models.Reservation;
import com.statestreet.car_reservation.repositories.CarInventoryRepository;
import com.statestreet.car_reservation.repositories.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;
    private final CarInventoryRepository carInventoryRepository;

    public ReservationService(ReservationRepository reservationRepository,
                              CarInventoryRepository carInventoryRepository) {
        this.reservationRepository = reservationRepository;
        this.carInventoryRepository = carInventoryRepository;
    }

    @Transactional
    public Reservation reserve(CreateReservationRequest request) {

        CarInventory inventory = carInventoryRepository.findByType(request.carType())
                .orElseThrow(() -> new NoCarAvailableException(request.carType()));

        Instant start = request.startDateTime().toInstant();
        Instant end = start.plus(request.days(), ChronoUnit.DAYS);

        long reserved = reservationRepository.countOverlapping(inventory, start, end);
        if (reserved >= inventory.getTotalCars()) {
            throw new NoCarAvailableException(inventory.getType());
        }

        Reservation reservation = new Reservation(inventory, request.userName(), start, request.days());
        return reservationRepository.save(reservation);
    }
}
