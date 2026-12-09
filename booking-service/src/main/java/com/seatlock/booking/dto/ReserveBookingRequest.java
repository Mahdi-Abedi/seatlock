package com.seatlock.booking.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record ReserveBookingRequest(
        @NotNull Long eventId,
        @NotNull Long seatId,
        @NotBlank String userId,
        @NotBlank String idempotencyKey
) {
}