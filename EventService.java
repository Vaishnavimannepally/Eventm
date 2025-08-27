package com.myproject.service;

import com.myproject.entity.Event;
import com.myproject.entity.User;
import com.myproject.exception.EventNotFoundException;
import com.myproject.exception.UnauthorizedAccessException;
import com.myproject.repository.EventRepository;
import com.myproject.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class EventService {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private UserRepository userRepository;

    // Create new event
    public Event createEvent(Event event) {
        if (event.getOrganizer() == null || event.getOrganizer().getId() == null) {
            throw new IllegalArgumentException("Organizer is required");
        }

        User organizer = userRepository.findById(event.getOrganizer().getId())
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found"));

        event.setOrganizer(organizer);
        event.setCreatedAt(LocalDateTime.now());
        event.setUpdatedAt(LocalDateTime.now());

        return eventRepository.save(event);
    }

    // Get event by ID
    public Event findById(Long id) {
        return eventRepository.findById(id)
                .orElseThrow(() -> new EventNotFoundException("Event with ID " + id + " not found"));
    }

    // Update event
    public Event updateEvent(Long id, Event updatedEvent, Long organizerId) {
        Event existingEvent = findById(id);

        if (!existingEvent.getOrganizer().getId().equals(organizerId)) {
            throw new UnauthorizedAccessException("Only the event organizer can update this event");
        }

        existingEvent.setEventName(updatedEvent.getEventName());
        existingEvent.setEventDate(updatedEvent.getEventDate());
        existingEvent.setLocation(updatedEvent.getLocation());
        existingEvent.setCapacity(updatedEvent.getCapacity());
        existingEvent.setDescription(updatedEvent.getDescription());
        existingEvent.setUpdatedAt(LocalDateTime.now());

        return eventRepository.save(existingEvent);
    }

    // Delete event
    public void deleteEvent(Long id, Long organizerId) {
        Event event = findById(id);

        if (!event.getOrganizer().getId().equals(organizerId)) {
            throw new UnauthorizedAccessException("Only the event organizer can delete this event");
        }

        // First, delete dependent entities if any (bookings, seat categories, payments)
        // You can also configure CascadeType.ALL in Event entity for automatic deletion
        // Here assuming you manually delete related entities
        // bookingRepository.deleteByEvent(event);
        // seatCategoryRepository.deleteByEvent(event);
        // paymentRepository.deleteByEvent(event);

        eventRepository.delete(event);
    }

    // Get all events
    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    // Get events by organizer
    public List<Event> getEventsByOrganizer(Long organizerId) {
        User organizer = userRepository.findById(organizerId)
                .orElseThrow(() -> new IllegalArgumentException("Organizer not found"));
        return eventRepository.findByOrganizer(organizer);
    }
}
