package com.seatlock.payment.service;

import com.seatlock.payment.dto.ChargeRequest;
import com.seatlock.payment.dto.ChargeResponse;
import com.seatlock.payment.entity.Payment;
import com.seatlock.payment.entity.PaymentStatus;
import com.seatlock.payment.repository.PaymentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.OffsetDateTime;

@Service
@RequiredArgsConstructor
public class PaymentService {

    private final PaymentRepository repository;

    @Transactional
    public ChargeResult charge(ChargeRequest req) {
        // 1. Idempotent replay
        var existing = repository.findByIdempotencyKey(req.idempotencyKey());
        if (existing.isPresent()) {
            return new ChargeResult(toResponse(existing.get()), false);
        }

        // 2. Simulate outcome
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
            // Concurrent duplicate with same idempotency key — return the winner.
            return repository.findByIdempotencyKey(req.idempotencyKey())
                    .map(ex -> new ChargeResult(toResponse(ex), false))
                    .orElseThrow(() -> e);
        }
    }

    private ChargeResponse toResponse(Payment p) {
        return new ChargeResponse(p.getId(), p.getBookingId(), p.getAmount(),
                p.getStatus().name(), p.getCompletedAt());
    }

    public record ChargeResult(ChargeResponse payment, boolean created) {
    }
}