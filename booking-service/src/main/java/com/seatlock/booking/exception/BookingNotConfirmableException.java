package com.seatlock.booking.exception;

import com.seatlock.booking.entity.BookingStatus;

public class BookingNotConfirmableException extends RuntimeException {
    public BookingNotConfirmableException(Long id, BookingStatus status) {
        super("Booking " + id + " cannot be confirmed in status " + status);
    }
}