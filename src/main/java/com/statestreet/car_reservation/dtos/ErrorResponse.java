package com.statestreet.car_reservation.dtos;

public record ErrorResponse(int status, String error, String message) {}
