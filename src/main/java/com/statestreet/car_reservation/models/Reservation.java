package com.statestreet.car_reservation.models;

import jakarta.persistence.*;
import lombok.Getter;

import java.time.LocalDateTime;

@Entity
@Getter
public class Reservation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CarType carType;

    @Column(nullable = false)
    private String userName;

    @Column(nullable = false)
    private LocalDateTime startDateTime;

    @Column(nullable = false)
    private LocalDateTime endDateTime;

    protected Reservation() {}

    public Reservation(CarType carType, String userName, LocalDateTime startDateTime, int days) {
        // todo make these exception with controller advice or move validation from here 
        if (days <= 0) throw new IllegalArgumentException("days must be positive");
        if (startDateTime == null) throw new IllegalArgumentException("startDateTime is required");
        this.carType = carType;
        this.userName = userName;
        this.startDateTime = startDateTime;
        this.endDateTime = startDateTime.plusDays(days);
    }
}
