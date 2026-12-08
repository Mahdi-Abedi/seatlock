package com.seatlock.catalog.repository;

import com.seatlock.catalog.entity.Event;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EventRepository extends JpaRepository<Event, Long> {
}
