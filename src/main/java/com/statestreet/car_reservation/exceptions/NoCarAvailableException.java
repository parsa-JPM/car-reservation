package com.statestreet.car_reservation.exceptions;

import com.statestreet.car_reservation.models.CarType;

public class NoCarAvailableException extends RuntimeException {

    public NoCarAvailableException(CarType carType) {
        super("Currently we don't have an available car for this type: " + carType);
    }
}
