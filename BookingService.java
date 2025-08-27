package com.myproject.service;

import com.myproject.entity.Booking;
import com.myproject.entity.User;
import com.myproject.entity.Event;
import com.myproject.exception.BookingNotFoundException;
import com.myproject.exception.UnauthorizedAccessException;
import com.myproject.repository.BookingRepository;
import com.myproject.repository.UserRepository;
import com.myproject.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepository bookingRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private EventRepository eventRepository;

    // Create new booking
    public Booking createBooking(Booking booking) {
        // Validate user exists
        if (booking.getUser() == null || booking.getUser().getId() == null) {
            throw new IllegalArgumentException("User is required");
        }

        User user = userRepository.findById(booking.getUser().getId())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        // Validate event exists
        if (booking.getEvent() == null || booking.getEvent().getId() == null) {
            throw new IllegalArgumentException("Event is required");
        }

        Event event = eventRepository.findById(booking.getEvent().getId())
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        booking.setUser(user);
        booking.setEvent(event);
        booking.setStatus(Booking.BookingStatus.PENDING);
        booking.setCreatedAt(LocalDateTime.now());
        booking.setUpdatedAt(LocalDateTime.now());

        return bookingRepository.save(booking);
    }

    // Get booking by ID
    public Booking findById(Long id) {
        return bookingRepository.findById(id)
                .orElseThrow(() -> new BookingNotFoundException("Booking with ID " + id + " not found"));
    }

    // Update booking
 // Update booking
    public Booking updateBooking(Long id, Booking updatedBooking, Long userId) {
        Booking existingBooking = findById(id);

        // ✅ ALLOW ADMIN OR BOOKING OWNER
        User currentUser = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        
        boolean isOwner = existingBooking.getUser().getId().equals(userId);
        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole());
        
        if (!isOwner && !isAdmin) {
            throw new UnauthorizedAccessException("Only the booking owner or admin can update this booking");
        }

        // Update status (admin can update any booking status)
        if (updatedBooking.getStatus() != null) {
            existingBooking.setStatus(updatedBooking.getStatus());
        }

        // Update other fields
        if (updatedBooking.getNumberOfTickets() != null) {
            existingBooking.setNumberOfTickets(updatedBooking.getNumberOfTickets());
        }
        
        if (updatedBooking.getTotalAmount() != null) {
            existingBooking.setTotalAmount(updatedBooking.getTotalAmount());
        }
        
        existingBooking.setUpdatedAt(LocalDateTime.now());

        return bookingRepository.save(existingBooking);
    }

    // Cancel booking
    public void cancelBooking(Long id, Long userId) {
        Booking booking = findById(id);

        // Check if the user is the owner of this booking
        if (!booking.getUser().getId().equals(userId)) {
            throw new UnauthorizedAccessException("Only the booking owner can cancel this booking");
        }

        booking.setStatus(Booking.BookingStatus.CANCELLED);
        booking.setUpdatedAt(LocalDateTime.now());
        bookingRepository.save(booking);
    }

    // Get all bookings
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    // Get bookings by user
    public List<Booking> getBookingsByUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        return bookingRepository.findByUser(user);
    }

    // Get bookings by event
    public List<Booking> getBookingsByEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));
        return bookingRepository.findByEvent(event);
    }

    // Get bookings by status
    public List<Booking> getBookingsByStatus(Booking.BookingStatus status) {
        return bookingRepository.findByStatus(status);
    }
}
