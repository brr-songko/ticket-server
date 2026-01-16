package com.example.ticket_server.booking.repository;

import com.example.ticket_server.entity.Booking;
import org.springframework.data.jpa.repository.JpaRepository;

public interface BookingRepository extends JpaRepository<Booking, Long> {
}
