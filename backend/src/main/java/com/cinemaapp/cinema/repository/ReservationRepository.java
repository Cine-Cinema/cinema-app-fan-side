package com.cinemaapp.cinema.repository;

import com.cinemaapp.cinema.entity.Reservation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface ReservationRepository extends JpaRepository<Reservation, UUID> {

    // Get all reservations belonging to a particular fan
    // Only retrieve reservations with the given status
    // Display the newest reservations first
    List<Reservation> findByFanEmailAndStatusOrderByCreatedAtDesc(
            String email,
            String status
    );

    // Find all confirmed reservations for a particular showtime
    List<Reservation> findByShowtime_IdAndStatus(
            Long showtimeId,
            String status
    );

    // Get all reservations belonging to a particular fan
    List<Reservation> findByFanEmailOrderByCreatedAtDesc(String email);

    List<Reservation> findByStatus(String status);
}