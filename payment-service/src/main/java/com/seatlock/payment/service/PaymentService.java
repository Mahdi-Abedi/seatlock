package com.seatlock.payment.service;

import com.seatlock.payment.dto.ChargeRequest;
import com.seatlock.payment.dto.ChargeResponse;
import com.seatlock.payment.entity.Payment;
import com.seatlock.payment.entity.PaymentStatus;
import com.seatlock.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestClient;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    private final PaymentRepository repository;
    private final RestClient bookingClient;

    @Transactional
    public ChargeResult charge(ChargeRequest req) {
        ChargeResult result = doCharge(req);

        // Notify booking only on new charges (not on idempotent replay).
        if (result.created()) {
            notifyBooking(result.payment());
        }
        return result;
    }

    @Transactional
    protected ChargeResult doCharge(ChargeRequest req) {
        var existing = repository.findByIdempotencyKey(req.idempotencyKey());
        if (existing.isPresent()) {
            return new ChargeResult(toResponse(existing.get()), false);
        }

        PaymentStatus outcome = req.simulatedOutcome() == ChargeRequest.SimulatedOutcome.FAILURE
                ? PaymentStatus.FAILED
                : PaymentStatus.SUCCEEDED;

        Payment p = new Payment();
        p.setBookingId(req.bookingId());
        p.setAmount(req.amount());
        p.setIdempotencyKey(req.idempotencyKey());
        p.setStatus(outcome);
        p.setCompletedAt(OffsetDateTime.now());

        try {
            Payment saved = repository.saveAndFlush(p);
            return new ChargeResult(toResponse(saved), true);
        } catch (DataIntegrityViolationException e) {
            return repository.findByIdempotencyKey(req.idempotencyKey())
                    .map(ex -> new ChargeResult(toResponse(ex), false))
                    .orElseThrow(() -> e);
        }
    }

    private void notifyBooking(ChargeResponse payment) {
        String path = payment.status().equals("SUCCEEDED")
                ? "/api/v1/bookings/" + payment.bookingId() + "/confirm"
                : "/api/v1/bookings/" + payment.bookingId() + "/cancel";
        try {
            bookingClient.post().uri(path).retrieve().toBodilessEntity();
        } catch (Exception e) {
            // Payment is already committed; do not fail the client.
            // Gap: booking may stay PENDING_PAYMENT until the expiry job runs.
            log.warn("Booking callback failed for payment {}: {}", payment.id(), e.getMessage());
        }
    }

    private ChargeResponse toResponse(Payment p) {
        return new ChargeResponse(p.getId(), p.getBookingId(), p.getAmount(),
                p.getStatus().name(), p.getCompletedAt());
    }

    public record ChargeResult(ChargeResponse payment, boolean created) {
    }
}