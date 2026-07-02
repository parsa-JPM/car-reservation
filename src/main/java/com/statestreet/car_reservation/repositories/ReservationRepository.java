package com.statestreet.car_reservation.repositories;

import com.statestreet.car_reservation.models.CarInventory;
import com.statestreet.car_reservation.models.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;

public interface ReservationRepository extends JpaRepository<Reservation, Long> {

    @Query("""
            SELECT COUNT(r) FROM Reservation r
            WHERE r.carInventory = :carInventory
              AND r.startDateTime < :end
              AND r.endDateTime > :start
            """)
    long countOverlapping(@Param("carInventory") CarInventory carInventory,
                          @Param("start") Instant start,
                          @Param("end") Instant end);
}
