package com.seatlock.catalog.controller;

import com.seatlock.catalog.dto.EventDetailResponse;
import com.seatlock.catalog.dto.SeatResponse;
import com.seatlock.catalog.service.CatalogQueryService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/events")
@RequiredArgsConstructor
public class EventController {

    private final CatalogQueryService catalogQueryService;

    @GetMapping("/{id}")
    public EventDetailResponse getEvent(@PathVariable Long id) {
        return catalogQueryService.getEvent(id);
    }

    @GetMapping("/{id}/seats")
    public List<SeatResponse> getSeats(@PathVariable Long id) {
        return catalogQueryService.getSeats(id);
    }
}
