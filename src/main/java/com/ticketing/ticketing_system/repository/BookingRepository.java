package com.ticketing.ticketing_system.repository;

import com.ticketing.ticketing_system.model.Booking;
import com.ticketing.ticketing_system.model.Event;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface BookingRepository extends JpaRepository<Booking, Long> {
    Optional<Booking> findByUserIdAndEvent_Id(Long userId, Long eventId);
}
