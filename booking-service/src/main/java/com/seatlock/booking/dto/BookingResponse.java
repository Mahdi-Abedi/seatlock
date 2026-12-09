package com.seatlock.booking.dto;

import java.time.OffsetDateTime;

public record BookingResponse(
        Long id,
        Long eventId,
        Long seatId,
        String userId,
        String status,
        OffsetDateTime createdAt,
        OffsetDateTime expiresAt
) {
}