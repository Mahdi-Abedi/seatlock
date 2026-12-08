package com.seatlock.catalog.dto;

import java.time.OffsetDateTime;

public record EventDetailResponse(
        Long id,
        String name,
        String venue,
        OffsetDateTime startsAt) {
}
