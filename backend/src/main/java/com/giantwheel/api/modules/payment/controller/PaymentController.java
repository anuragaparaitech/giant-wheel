
package com.giantwheel.api.modules.payment.controller;

import com.giantwheel.api.modules.payment.dto.InitiatePaymentRequest;
import com.giantwheel.api.modules.payment.dto.VerifyPaymentRequest;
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

        Long userId = getUserId(authentication);

        return paymentService.initiatePayment(userId, request);
    }

    // Verify Razorpay payment
    @PostMapping("/verify")
    @ResponseStatus(HttpStatus.OK)
    public Payment verifyPayment(
            @RequestBody VerifyPaymentRequest request,
            Authentication authentication) {

        Long userId = getUserId(authentication);

        return paymentService.verifyPayment(userId, request);
    }

    // Get logged-in user ID
    private Long getUserId(Authentication authentication) {

        try {
            return Long.parseLong(authentication.getName());

        } catch (NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED,
                    "Invalid user identity");
        }
    }
}
