
package com.giantwheel.api.modules.payment.service;

import com.giantwheel.api.modules.payment.entity.Payment;
import com.giantwheel.api.modules.payment.repository.PaymentRepository;
import com.giantwheel.api.modules.participation.entity.Participation;
import com.giantwheel.api.modules.participation.repository.ParticipationRepository;
import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.repository.CampaignRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class PaymentLedgerService {

    private final PaymentRepository paymentRepository;
    private final ParticipationRepository participationRepository;
    private final CampaignRepository campaignRepository;

    public PaymentLedgerService(
            PaymentRepository paymentRepository,
            ParticipationRepository participationRepository,
            CampaignRepository campaignRepository) {

        this.paymentRepository = paymentRepository;
        this.participationRepository = participationRepository;
        this.campaignRepository = campaignRepository;
    }

    @Transactional
    public Payment recordCapturedPayment(
            String razorpayOrderId,
            String razorpayPaymentId,
            Long userId) {

        // Lock payment row
        Payment payment = paymentRepository
                .findByRazorpayOrderIdForUpdate(razorpayOrderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment order not found"));

        // Check duplicate transaction
        Optional<Payment> existingPayment =
                paymentRepository.findByTransactionId(razorpayPaymentId);

        if (existingPayment.isPresent()
                && !existingPayment.get().getId().equals(payment.getId())) {

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Duplicate payment transaction");
        }

        // Handle repeated verification request
        if (razorpayPaymentId.equals(payment.getTransactionId())
                && "CAPTURED".equalsIgnoreCase(payment.getPaymentStatus())) {
            return payment;
        }

        if (payment.getTransactionId() != null) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Payment already processed");
        }

        if (!"PENDING".equalsIgnoreCase(payment.getPaymentStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Payment is not pending");
        }

        // Find participation
        Participation participation = participationRepository
                .findById(payment.getParticipationId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Participation not found"));

        if (!participation.getUserId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        // Lock campaign row
        Campaign campaign = campaignRepository
                .findByIdForUpdate(participation.getCampaignId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Campaign not found"));

        // Update campaign collected amount
        BigDecimal newCollectedAmount =
                campaign.getCollectedAmount().add(payment.getAmount());

        campaign.setCollectedAmount(newCollectedAmount);

        // Lock entries when target is reached
        if (newCollectedAmount.compareTo(campaign.getTargetAmount()) >= 0) {
            campaign.setEntriesLocked(true);
        }

        // Mark payment as captured
        payment.setTransactionId(razorpayPaymentId);
        payment.setPaymentStatus("CAPTURED");
        payment.setCapturedAt(LocalDateTime.now());

        campaignRepository.save(campaign);

        return paymentRepository.save(payment);
    }
}
