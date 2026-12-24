
package com.giantwheel.api.modules.payment.service;

import com.giantwheel.api.modules.payment.dto.InitiatePaymentRequest;
import com.giantwheel.api.modules.payment.dto.VerifyPaymentRequest;
import com.giantwheel.api.modules.payment.entity.Payment;
import com.giantwheel.api.modules.payment.repository.PaymentRepository;
import com.giantwheel.api.modules.payment.gateway.RazorpayOrderService;
import com.giantwheel.api.modules.payment.gateway.RazorpaySignatureService;
import com.giantwheel.api.modules.participation.entity.Participation;
import com.giantwheel.api.modules.participation.repository.ParticipationRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ParticipationRepository participationRepository;
    private final RazorpayOrderService razorpayOrderService;
    private final RazorpaySignatureService signatureService;
    private final PaymentLedgerService paymentLedgerService;

    public PaymentService(
            PaymentRepository paymentRepository,
            ParticipationRepository participationRepository,
            RazorpayOrderService razorpayOrderService,
            RazorpaySignatureService signatureService,
            PaymentLedgerService paymentLedgerService) {

        this.paymentRepository = paymentRepository;
        this.participationRepository = participationRepository;
        this.razorpayOrderService = razorpayOrderService;
        this.signatureService = signatureService;
        this.paymentLedgerService = paymentLedgerService;
    }

    // Initiate Razorpay payment
    public Payment initiatePayment(
            Long userId,
            InitiatePaymentRequest request) {

        if (request.getParticipationId() == null
                || request.getAmount() == null
                || request.getPaymentMethod() == null
                || request.getPaymentMethod().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid payment request");
        }

        Participation participation =
                participationRepository.findById(request.getParticipationId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Participation not found"));

        if (!participation.getUserId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        if (request.getAmount().compareTo(participation.getAmount()) != 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Payment amount does not match");
        }

        final long amountPaise;

        try {
            amountPaise = participation.getAmount()
                    .movePointRight(2)
                    .longValueExact();
        } catch (ArithmeticException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid payment amount");
        }

        Payment payment = paymentRepository
                .findByParticipationId(participation.getId())
                .orElseGet(Payment::new);

        if ("CAPTURED".equalsIgnoreCase(payment.getPaymentStatus())
                || "SUCCESS".equalsIgnoreCase(payment.getPaymentStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Payment already completed");
        }

        if ("PENDING".equalsIgnoreCase(payment.getPaymentStatus())
                && payment.getRazorpayOrderId() != null
                && !payment.getRazorpayOrderId().isBlank()) {
            return payment;
        }

        payment.setParticipationId(participation.getId());
        payment.setAmount(participation.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentStatus("PENDING");
        payment.setTransactionId(null);
        payment.setCapturedAt(null);
        payment.setRazorpayOrderId(null);

        payment = paymentRepository.saveAndFlush(payment);

        try {
            String receipt = "payment_" + payment.getId();

            String orderId = razorpayOrderService.createOrder(
                    amountPaise, receipt);

            payment.setRazorpayOrderId(orderId);

            return paymentRepository.save(payment);

        } catch (RuntimeException e) {

            payment.setPaymentStatus("FAILED");
            paymentRepository.save(payment);

            throw e;
        }
    }

    // Verify Razorpay payment
    public Payment verifyPayment(
            Long userId,
            VerifyPaymentRequest request) {

        if (request == null
                || isBlank(request.getRazorpayOrderId())
                || isBlank(request.getRazorpayPaymentId())
                || isBlank(request.getRazorpaySignature())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid verification request");
        }

        // Find the order from our database
        Payment payment = paymentRepository
                .findByRazorpayOrderId(request.getRazorpayOrderId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment order not found"));

        // Check participation ownership
        Participation participation = participationRepository
                .findById(payment.getParticipationId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Participation not found"));

        if (!participation.getUserId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        // Use the order ID stored in our database
        boolean validSignature =
                signatureService.verifyCheckoutSignature(
                        payment.getRazorpayOrderId(),
                        request.getRazorpayPaymentId(),
                        request.getRazorpaySignature());

        if (!validSignature) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid Razorpay signature");
        }

        // Fetch actual payment details from Razorpay
        RazorpayOrderService.RazorpayPaymentDetails details =
                razorpayOrderService.fetchPaymentDetails(
                        request.getRazorpayPaymentId());

        // Verify order and payment IDs
        if (!payment.getRazorpayOrderId().equals(details.orderId())
                || !request.getRazorpayPaymentId().equals(details.paymentId())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Payment details do not match");
        }

        // Verify payment amount
        long expectedAmount;

        try {
            expectedAmount = payment.getAmount()
                    .movePointRight(2)
                    .longValueExact();
        } catch (ArithmeticException e) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid stored payment amount");
        }

        if (expectedAmount != details.amount()
                || !"INR".equalsIgnoreCase(details.currency())) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Payment amount or currency mismatch");
        }

        // Only captured payments can update the ledger
        if (!details.captured()
                || !"captured".equalsIgnoreCase(details.status())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Payment is not captured yet");
        }

        // Update payment and campaign ledger transactionally
        return paymentLedgerService.recordCapturedPayment(
                payment.getRazorpayOrderId(),
                details.paymentId(),
                userId);
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
