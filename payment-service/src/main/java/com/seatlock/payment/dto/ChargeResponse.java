package com.seatlock.payment.dto;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public record ChargeResponse(
        Long id,
        Long bookingId,
        BigDecimal amount,
        String status,
        OffsetDateTime completedAt
) {
}