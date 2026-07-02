package com.statestreet.car_reservation.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;

@Entity
@Getter
@Setter
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "car_inventory_id", nullable = false)
    private CarInventory carInventory;

    @Column(nullable = false)
    private String userName;

    @Column(nullable = false)
    private Instant startDateTime;

    @Column(nullable = false)
    private Instant endDateTime;

    protected Reservation() {}

    public Reservation(CarInventory carInventory, String userName, Instant startDateTime, int days) {
        this.carInventory = carInventory;
        this.userName = userName;
        this.startDateTime = startDateTime;
        this.endDateTime = startDateTime.plus(days, java.time.temporal.ChronoUnit.DAYS);
    }

    public String getCarType() {
        return carInventory != null ? carInventory.getType() : null;
    }
}
