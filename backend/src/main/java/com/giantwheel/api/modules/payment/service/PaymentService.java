
package com.giantwheel.api.modules.payment.service;

import com.giantwheel.api.modules.payment.dto.InitiatePaymentRequest;
import com.giantwheel.api.modules.payment.entity.Payment;
import com.giantwheel.api.modules.payment.repository.PaymentRepository;
import com.giantwheel.api.modules.participation.entity.Participation;
import com.giantwheel.api.modules.participation.repository.ParticipationRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final ParticipationRepository participationRepository;

    public PaymentService(
            PaymentRepository paymentRepository,
            ParticipationRepository participationRepository) {

        this.paymentRepository = paymentRepository;
        this.participationRepository = participationRepository;
    }

    public Payment initiatePayment(
            Long userId,
            InitiatePaymentRequest request) {

        // Check request data
        if (request.getParticipationId() == null
                || request.getAmount() == null
                || request.getPaymentMethod() == null
                || request.getPaymentMethod().isBlank()) {

            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Invalid payment request");
        }

        // Find participation
        Participation participation =
                participationRepository.findById(request.getParticipationId())
                        .orElseThrow(() -> new ResponseStatusException(
                                HttpStatus.NOT_FOUND, "Participation not found"));

        // Check participation owner
        if (!participation.getUserId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        // Verify payment amount
        if (request.getAmount().compareTo(participation.getAmount()) != 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Payment amount does not match");
        }

        // Create pending payment record
        Payment payment = new Payment();

        payment.setParticipationId(participation.getId());
        payment.setAmount(participation.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setPaymentStatus("PENDING");

        return paymentRepository.save(payment);
    }
}
