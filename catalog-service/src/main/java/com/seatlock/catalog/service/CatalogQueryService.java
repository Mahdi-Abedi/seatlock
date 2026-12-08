package com.seatlock.catalog.service;

import com.seatlock.catalog.dto.EventDetailResponse;
import com.seatlock.catalog.dto.SeatResponse;
import com.seatlock.catalog.entity.Event;
import com.seatlock.catalog.exception.EventNotFoundException;
import com.seatlock.catalog.repository.EventRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
@RequiredArgsConstructor
public class CatalogQueryService {

    private final EventRepository eventRepository;

    public EventDetailResponse getEvent(Long id) {
        Event event = eventRepository.findById(id).orElseThrow(() -> new EventNotFoundException(id));
        return new EventDetailResponse(event.getId(), event.getName(), event.getVenue(), event.getStartsAt());
    }

    public List<SeatResponse> getSeats(Long eventId) {
        if (!eventRepository.existsById(eventId)) {
            throw new EventNotFoundException(eventId);
        }

        return eventRepository.findById(eventId)
                .map(Event::getSeats)
                .orElseThrow(() -> new EventNotFoundException(eventId))
                .stream()
                .map(s -> new SeatResponse(eventId, s.getSeatNumber(), s.getSeatSection()))
                .toList();

    }
}
