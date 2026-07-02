package com.statestreet.car_reservation.exceptions;

public class NoCarAvailableException extends RuntimeException {

    public NoCarAvailableException(String carType) {
        super("Currently we don't have an available car for this type: " + carType);
    }
}
