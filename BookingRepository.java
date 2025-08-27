package com.myproject.repository;

import com.myproject.entity.Booking;
import com.myproject.entity.User;
import com.myproject.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Find bookings by user
    List<Booking> findByUser(User user);

    // Find bookings by event
    List<Booking> findByEvent(Event event);

    // Find bookings by status
    List<Booking> findByStatus(Booking.BookingStatus status);

    // Count bookings by event organizer ID
    Long countByEventOrganizerId(Long organizerId);

    // Count bookings by event organizer ID and status
    Long countByEventOrganizerIdAndStatus(Long organizerId, Booking.BookingStatus status);
}
