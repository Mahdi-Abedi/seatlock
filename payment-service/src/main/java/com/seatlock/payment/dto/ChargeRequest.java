package com.seatlock.payment.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ChargeRequest(
        @NotNull Long bookingId,
        @NotNull @DecimalMin(value = "0.01") BigDecimal amount,
        @NotBlank String idempotencyKey,
        SimulatedOutcome simulatedOutcome
) {
    public enum SimulatedOutcome {SUCCESS, FAILURE}
}