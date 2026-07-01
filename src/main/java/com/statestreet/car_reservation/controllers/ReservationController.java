package com.statestreet.car_reservation.controllers;

import com.statestreet.car_reservation.dtos.CreateReservationRequest;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/reservations")
public class ReservationController {

    @PostMapping
    public ResponseEntity<Void> create(@Valid @RequestBody CreateReservationRequest request) {
        // todo: delegate to service
        return ResponseEntity.ok().build();
    }
}
