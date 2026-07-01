package com.statestreet.car_reservation.models;

public enum CarType {
    SEDAN(5),
    SUV(3),
    VAN(2);

    public final int totalCars;

    CarType(int totalCars) {
        this.totalCars = totalCars;
    }
}
