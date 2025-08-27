package com.myproject.repository;

import com.myproject.entity.SeatCategory;
import com.myproject.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SeatCategoryRepository extends JpaRepository<SeatCategory, Long> {

    // Find seat categories by event
    List<SeatCategory> findByEvent(Event event);

    // Find seat categories by event ID
    List<SeatCategory> findByEventId(Long eventId);
}
