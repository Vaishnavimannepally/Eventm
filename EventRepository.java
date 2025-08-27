package com.myproject.repository;

import com.myproject.entity.Event;
import com.myproject.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EventRepository extends JpaRepository<Event, Long> {

    // Find events by organizer
    List<Event> findByOrganizer(User organizer);

    // Count events by organizer ID
    Long countByOrganizerId(Long organizerId);

    // Find top events by organizer with booking count and revenue
    @Query("SELECT e.id, e.eventName, COUNT(b), SUM(b.totalAmount) FROM Event e " +
            "LEFT JOIN e.bookings b WHERE e.organizer.id = :organizerId " +
            "GROUP BY e.id, e.eventName ORDER BY COUNT(b) DESC")
    List<Object[]> findTopEventsByOrganizerId(@Param("organizerId") Long organizerId);
}
