package com.giantwheel.api.modules.payment.controller;

import com.giantwheel.api.modules.payment.dto.InitiatePaymentRequest;
import com.giantwheel.api.modules.payment.entity.Payment;
import com.giantwheel.api.modules.payment.service.PaymentService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    // Initiate payment
    @PostMapping("/initiate")
    @ResponseStatus(HttpStatus.CREATED)
    public Payment initiatePayment(
            @RequestBody InitiatePaymentRequest request,
            Authentication authentication) {

        try {
            Long userId = Long.parseLong(authentication.getName());

            return paymentService.initiatePayment(userId, request);

        } catch (NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid user identity");
        }
    }
}
