package com.statestreet.car_reservation.dtos;

import com.statestreet.car_reservation.validation.ValidCarType;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.ZonedDateTime;

public record CreateReservationRequest(
        @NotBlank String userName,
        @NotBlank @ValidCarType String carType,
        @NotNull @Future ZonedDateTime startDateTime,
        @Min(1) int days
) {}
