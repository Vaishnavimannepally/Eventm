package com.myproject.service;

import com.myproject.entity.Event;
import com.myproject.entity.User;
import com.myproject.exception.EventNotFoundException;
import com.myproject.exception.UnauthorizedAccessException;
import com.myproject.repository.EventRepository;
import com.myproject.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class EventServiceTest {

    @Mock
    private EventRepository eventRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private EventService eventService;

    private User organizer;
    private Event event;

    @BeforeEach
    void setUp() {
        organizer = new User("John Doe", "john@example.com", "password", "1234567890", "ORGANIZER");
        organizer.setId(1L);

        event = new Event("Tech Conference", LocalDateTime.now().plusDays(30),
                "Conference Center", 100, "Annual tech conference", organizer);
        event.setId(1L);
    }

    @Test
    void testCreateEvent_Success() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.of(organizer));
        when(eventRepository.save(any(Event.class))).thenReturn(event);

        // Act
        Event createdEvent = eventService.createEvent(event);

        // Assert
        assertNotNull(createdEvent);
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void testCreateEvent_OrganizerNotFound() {
        // Arrange
        when(userRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(IllegalArgumentException.class, () -> eventService.createEvent(event));
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void testFindById_Success() {
        // Arrange
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        // Act
        Event foundEvent = eventService.findById(1L);

        // Assert
        assertNotNull(foundEvent);
        assertEquals(1L, foundEvent.getId());
        assertEquals("Tech Conference", foundEvent.getEventName());
    }

    @Test
    void testFindById_NotFound() {
        // Arrange
        when(eventRepository.findById(1L)).thenReturn(Optional.empty());

        // Act & Assert
        assertThrows(EventNotFoundException.class, () -> eventService.findById(1L));
    }

    @Test
    void testUpdateEvent_Success() {
        // Arrange
        Event updatedEvent = new Event("Updated Tech Conference", LocalDateTime.now().plusDays(30),
                "New Conference Center", 150, "Updated tech conference", organizer);

        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));
        when(eventRepository.save(any(Event.class))).thenReturn(updatedEvent);

        // Act
        Event result = eventService.updateEvent(1L, updatedEvent, 1L);

        // Assert
        assertNotNull(result);
        assertEquals("Updated Tech Conference", result.getEventName());
        assertEquals(150, result.getCapacity());
        verify(eventRepository).save(any(Event.class));
    }

    @Test
    void testUpdateEvent_Unauthorized() {
        // Arrange
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        // Act & Assert
        assertThrows(UnauthorizedAccessException.class, () -> eventService.updateEvent(1L, event, 2L)); // Different
                                                                                                        // organizer ID
        verify(eventRepository, never()).save(any(Event.class));
    }

    @Test
    void testDeleteEvent_Success() {
        // Arrange
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        // Act
        eventService.deleteEvent(1L, 1L);

        // Assert
        verify(eventRepository).deleteById(1L);
    }

    @Test
    void testDeleteEvent_Unauthorized() {
        // Arrange
        when(eventRepository.findById(1L)).thenReturn(Optional.of(event));

        // Act & Assert
        assertThrows(UnauthorizedAccessException.class, () -> eventService.deleteEvent(1L, 2L)); // Different organizer
                                                                                                 // ID
        verify(eventRepository, never()).deleteById(any());
    }

    @Test
    void testGetAllEvents() {
        // Arrange
        List<Event> events = Arrays.asList(event);
        when(eventRepository.findAll()).thenReturn(events);

        // Act
        List<Event> result = eventService.getAllEvents();

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(event, result.get(0));
    }

    @Test
    void testGetEventsByOrganizer() {
        // Arrange
        List<Event> events = Arrays.asList(event);
        when(userRepository.findById(1L)).thenReturn(Optional.of(organizer));
        when(eventRepository.findByOrganizer(organizer)).thenReturn(events);

        // Act
        List<Event> result = eventService.getEventsByOrganizer(1L);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertEquals(event, result.get(0));
    }
}
