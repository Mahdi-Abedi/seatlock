package com.seatlock.payment.controller;

import com.seatlock.payment.dto.ChargeRequest;
import com.seatlock.payment.dto.ChargeResponse;
import com.seatlock.payment.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {

    private final PaymentService service;

    public PaymentController(PaymentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<ChargeResponse> charge(@Valid @RequestBody ChargeRequest req) {
        var result = service.charge(req);
        return ResponseEntity
                .status(result.created() ? HttpStatus.CREATED : HttpStatus.OK)
                .body(result.payment());
    }
}