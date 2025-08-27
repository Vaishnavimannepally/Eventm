package com.myproject.service;

import com.myproject.entity.SeatCategory;
import com.myproject.entity.Event;
import com.myproject.exception.SeatCategoryNotFoundException;
import com.myproject.exception.UnauthorizedAccessException;
import com.myproject.repository.SeatCategoryRepository;
import com.myproject.repository.EventRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class SeatCategoryService {

    @Autowired
    private SeatCategoryRepository seatCategoryRepository;

    @Autowired
    private EventRepository eventRepository;

    // Create new seat category
    public SeatCategory createSeatCategory(SeatCategory seatCategory) {
        // Validate event exists
        if (seatCategory.getEvent() == null || seatCategory.getEvent().getId() == null) {
            throw new IllegalArgumentException("Event is required");
        }

        Event event = eventRepository.findById(seatCategory.getEvent().getId())
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        seatCategory.setEvent(event);
        seatCategory.setAvailableSeats(seatCategory.getTotalSeats()); // Initially all seats are available
        seatCategory.setCreatedAt(LocalDateTime.now());
        seatCategory.setUpdatedAt(LocalDateTime.now());

        return seatCategoryRepository.save(seatCategory);
    }

    // Get seat category by ID
    public SeatCategory findById(Long id) {
        return seatCategoryRepository.findById(id)
                .orElseThrow(() -> new SeatCategoryNotFoundException("Seat category with ID " + id + " not found"));
    }

    // Update seat category
    public SeatCategory updateSeatCategory(Long id, SeatCategory updatedSeatCategory, Long organizerId) {
        SeatCategory existingSeatCategory = findById(id);

        // Check if the user is the organizer of the event
        if (!existingSeatCategory.getEvent().getOrganizer().getId().equals(organizerId)) {
            throw new UnauthorizedAccessException("Only the event organizer can update seat categories");
        }

        existingSeatCategory.setCategoryName(updatedSeatCategory.getCategoryName());
        existingSeatCategory.setDescription(updatedSeatCategory.getDescription());
        existingSeatCategory.setPrice(updatedSeatCategory.getPrice());
        existingSeatCategory.setUpdatedAt(LocalDateTime.now());

        return seatCategoryRepository.save(existingSeatCategory);
    }

    // Delete seat category
    public void deleteSeatCategory(Long id, Long organizerId) {
        SeatCategory seatCategory = findById(id);

        // Check if the user is the organizer of the event
        if (!seatCategory.getEvent().getOrganizer().getId().equals(organizerId)) {
            throw new UnauthorizedAccessException("Only the event organizer can delete seat categories");
        }

        seatCategoryRepository.deleteById(id);
    }

    // Get all seat categories
    public List<SeatCategory> getAllSeatCategories() {
        return seatCategoryRepository.findAll();
    }

    // Get seat categories by event
    public List<SeatCategory> getSeatCategoriesByEvent(Long eventId) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));
        return seatCategoryRepository.findByEvent(event);
    }

    // Get seat category availability
    public SeatCategory getSeatCategoryAvailability(Long id) {
        return findById(id);
    }
}
