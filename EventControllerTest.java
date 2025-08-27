package com.myproject.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.myproject.entity.Event;
import com.myproject.entity.User;
import com.myproject.service.EventService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class EventControllerTest {

        private MockMvc mockMvc;

        @Mock
        private EventService eventService;

        @InjectMocks
        private EventController eventController;

        private final ObjectMapper objectMapper = new ObjectMapper().registerModule(new JavaTimeModule());

        private void setupMockMvc() {
                if (mockMvc == null) {
                        mockMvc = MockMvcBuilders.standaloneSetup(eventController).build();
                }
        }

        @Test
        void testCreateEvent() throws Exception {
                setupMockMvc();

                User organizer = new User("John Doe", "john@example.com", "password", "1234567890", "ORGANIZER");
                organizer.setId(1L);

                Event event = new Event("Tech Conference", LocalDateTime.now().plusDays(30),
                                "Conference Center", 100, "Annual tech conference", organizer);
                event.setId(1L);

                Mockito.when(eventService.createEvent(any(Event.class))).thenReturn(event);

                mockMvc.perform(post("/api/events")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(event)))
                                .andExpect(status().isCreated())
                                .andExpect(jsonPath("$.id").value(1L))
                                .andExpect(jsonPath("$.eventName").value("Tech Conference"));
        }

        @Test
        void testGetEventById() throws Exception {
                setupMockMvc();

                User organizer = new User("John Doe", "john@example.com", "password", "1234567890", "ORGANIZER");
                organizer.setId(1L);

                Event event = new Event("Tech Conference", LocalDateTime.now().plusDays(30),
                                "Conference Center", 100, "Annual tech conference", organizer);
                event.setId(1L);

                Mockito.when(eventService.findById(1L)).thenReturn(event);

                mockMvc.perform(get("/api/events/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.id").value(1L))
                                .andExpect(jsonPath("$.eventName").value("Tech Conference"));
        }

        @Test
        void testUpdateEvent() throws Exception {
                setupMockMvc();

                User organizer = new User("John Doe", "john@example.com", "password", "1234567890", "ORGANIZER");
                organizer.setId(1L);

                Event updatedEvent = new Event("Updated Tech Conference", LocalDateTime.now().plusDays(30),
                                "New Conference Center", 150, "Updated tech conference", organizer);
                updatedEvent.setId(1L);

                Mockito.when(eventService.updateEvent(eq(1L), any(Event.class), eq(1L))).thenReturn(updatedEvent);

                mockMvc.perform(put("/api/events/1?organizerId=1")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(updatedEvent)))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.eventName").value("Updated Tech Conference"))
                                .andExpect(jsonPath("$.capacity").value(150));
        }

        @Test
        void testDeleteEvent() throws Exception {
                setupMockMvc();

                Mockito.doNothing().when(eventService).deleteEvent(1L, 1L);

                mockMvc.perform(delete("/api/events/1?organizerId=1"))
                                .andExpect(status().isOk())
                                .andExpect(content().string("Event deleted successfully"));
        }

        @Test
        void testGetAllEvents() throws Exception {
                setupMockMvc();

                User organizer = new User("John Doe", "john@example.com", "password", "1234567890", "ORGANIZER");
                organizer.setId(1L);

                Event event1 = new Event("Tech Conference", LocalDateTime.now().plusDays(30),
                                "Conference Center", 100, "Annual tech conference", organizer);
                event1.setId(1L);
                Event event2 = new Event("Music Festival", LocalDateTime.now().plusDays(60),
                                "Park", 500, "Summer music festival", organizer);
                event2.setId(2L);

                List<Event> events = Arrays.asList(event1, event2);
                Mockito.when(eventService.getAllEvents()).thenReturn(events);

                mockMvc.perform(get("/api/events"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].id").value(1L))
                                .andExpect(jsonPath("$[1].id").value(2L));
        }

        @Test
        void testGetEventsByOrganizer() throws Exception {
                setupMockMvc();

                User organizer = new User("John Doe", "john@example.com", "password", "1234567890", "ORGANIZER");
                organizer.setId(1L);

                Event event = new Event("Tech Conference", LocalDateTime.now().plusDays(30),
                                "Conference Center", 100, "Annual tech conference", organizer);
                event.setId(1L);

                List<Event> events = Arrays.asList(event);
                Mockito.when(eventService.getEventsByOrganizer(1L)).thenReturn(events);

                mockMvc.perform(get("/api/events/organizer/1"))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$[0].id").value(1L));
        }
}
