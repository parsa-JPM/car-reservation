package com.statestreet.car_reservation.services;

import com.statestreet.car_reservation.dtos.CreateReservationRequest;
import com.statestreet.car_reservation.exceptions.NoCarAvailableException;
import com.statestreet.car_reservation.models.CarType;
import com.statestreet.car_reservation.models.Reservation;
import com.statestreet.car_reservation.repositories.ReservationRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Isolation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
public class ReservationService {

    private final ReservationRepository reservationRepository;

    public ReservationService(ReservationRepository reservationRepository) {
        this.reservationRepository = reservationRepository;
    }

    @Transactional(isolation = Isolation.SERIALIZABLE)
    public Reservation reserve(CreateReservationRequest request) {
        CarType carType = CarType.valueOf(request.carType());
        Instant start = request.startDateTime().toInstant();
        Instant end = start.plus(request.days(), ChronoUnit.DAYS);

        long reserved = reservationRepository.countOverlapping(carType, start, end);
        if (reserved >= carType.totalCars) {
            throw new NoCarAvailableException(carType);
        }

        Reservation reservation = new Reservation(carType, request.userName(), start, request.days());
        return reservationRepository.save(reservation);
    }
}
