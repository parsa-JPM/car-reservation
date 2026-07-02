package com.statestreet.car_reservation.dtos;

import com.statestreet.car_reservation.models.Reservation;

import java.time.Instant;

public record ReservationResponse(
        String userName,
        String carType,
        Instant startDateTime,
        Instant endDateTime
) {
    public static ReservationResponse from(Reservation reservation) {
        return new ReservationResponse(
                reservation.getUserName(),
                reservation.getCarType(),
                reservation.getStartDateTime(),
                reservation.getEndDateTime()
        );
    }
}
