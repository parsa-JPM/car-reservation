package com.statestreet.car_reservation.models;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

@Entity
@Getter
@Setter
public class CarInventory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String type;

    @Column(nullable = false)
    private int totalCars;

    protected CarInventory() {}

    public CarInventory(String type, int totalCars) {
        this.type = type;
        this.totalCars = totalCars;
    }
}
