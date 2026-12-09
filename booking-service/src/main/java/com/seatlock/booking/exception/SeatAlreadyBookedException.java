package com.seatlock.booking.exception;

import jakarta.validation.constraints.NotNull;

public class SeatAlreadyBookedException extends RuntimeException {
    public SeatAlreadyBookedException(@NotNull Long eventId, @NotNull Long seatId) {
        super("Seat already booked: event=" + eventId + ", seat=" + seatId);
    }
}
