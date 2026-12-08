package com.seatlock.catalog.dto;

public record SeatResponse(
        Long id,
        String seatNumber,
        String seatSection) {
}
