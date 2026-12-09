package com.seatlock.booking.service;

import com.seatlock.booking.dto.BookingResponse;
import com.seatlock.booking.dto.ReserveBookingRequest;
import com.seatlock.booking.entity.Booking;
import com.seatlock.booking.entity.BookingStatus;
import com.seatlock.booking.exception.SeatAlreadyBookedException;
import com.seatlock.booking.repository.BookingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class BookingService {
    private static final Duration HOLD = Duration.ofMinutes(10);

    private final BookingRepository repository;
    private final SeatLockService lockService;
    private final TransactionTemplate tx;

    public ReserveResult reserve(ReserveBookingRequest req) {
        // 1. Fast path: idempotent replay.
        Optional<Booking> existing = repository.findByIdempotencyKey(req.idempotencyKey());
        if (existing.isPresent()) {
            return new ReserveResult(toResponse(existing.get()), false);
        }

        // 2. Try the fast lock (best-effort; Redis may be down, DB still guards us).
        String lockToken = lockService.tryAcquire(req.eventId(), req.seatId());
        if (lockToken == null) {
            // Maybe another request with the same key just finished?
            Optional<Booking> replay = repository.findByIdempotencyKey(req.idempotencyKey());
            if (replay.isPresent()) {
                return new ReserveResult(toResponse(replay.get()), false);
            }
            throw new SeatAlreadyBookedException(req.eventId(), req.seatId());
        }

        boolean keepLock = false;
        try {
            Booking booking = tx.execute(status -> {
                Booking b = new Booking();
                b.setEventId(req.eventId());
                b.setSeatId(req.seatId());
                b.setUserId(req.userId());
                b.setIdempotencyKey(req.idempotencyKey());
                b.setStatus(BookingStatus.PENDING_PAYMENT);
                b.setExpiresAt(OffsetDateTime.now().plus(HOLD));
                return repository.saveAndFlush(b);
            });
            keepLock = true;
            return new ReserveResult(toResponse(booking), true);
        } catch (DataIntegrityViolationException e) {
            // Two possible causes: idempotency replay, or seat conflict.
            Optional<Booking> replay = repository.findByIdempotencyKey(req.idempotencyKey());
            if (replay.isPresent()) {
                return new ReserveResult(toResponse(replay.get()), false);
            }
            throw new SeatAlreadyBookedException(req.eventId(), req.seatId());
        } finally {
            if (!keepLock) {
                lockService.release(req.eventId(), req.seatId(), lockToken);
            }
        }
    }

    private BookingResponse toResponse(Booking b) {
        return new BookingResponse(b.getId(), b.getEventId(), b.getSeatId(),
                b.getUserId(), b.getStatus().name(), b.getCreatedAt(), b.getExpiresAt());
    }

    public record ReserveResult(BookingResponse booking, boolean created) {
    }
}
