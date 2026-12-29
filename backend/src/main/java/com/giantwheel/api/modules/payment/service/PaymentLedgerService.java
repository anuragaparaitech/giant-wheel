package com.giantwheel.api.modules.payment.service;

import com.giantwheel.api.modules.payment.entity.Payment;
import com.giantwheel.api.modules.payment.repository.PaymentRepository;
import com.giantwheel.api.modules.participation.entity.Participation;
import com.giantwheel.api.modules.participation.repository.ParticipationRepository;
import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.entity.CampaignRound;
import com.giantwheel.api.modules.campaign.repository.CampaignRepository;
import com.giantwheel.api.modules.campaign.repository.CampaignRoundRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.Optional;

@Service
public class PaymentLedgerService {

    private final PaymentRepository paymentRepository;
    private final ParticipationRepository participationRepository;
    private final CampaignRepository campaignRepository;
    private final CampaignRoundRepository campaignRoundRepository;

    public PaymentLedgerService(
            PaymentRepository paymentRepository,
            ParticipationRepository participationRepository,
            CampaignRepository campaignRepository,
            CampaignRoundRepository campaignRoundRepository) {

        this.paymentRepository = paymentRepository;
        this.participationRepository = participationRepository;
        this.campaignRepository = campaignRepository;
        this.campaignRoundRepository = campaignRoundRepository;
    }

    @Transactional
    public Payment recordCapturedPayment(
            String razorpayOrderId,
            String razorpayPaymentId,
            Long userId) {

        Payment payment = paymentRepository
                .findByRazorpayOrderIdForUpdate(razorpayOrderId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Payment order not found"));

        Optional<Payment> existingPayment =
                paymentRepository.findByTransactionId(razorpayPaymentId);

        if (existingPayment.isPresent()
                && !existingPayment.get().getId().equals(payment.getId())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Duplicate payment transaction");
        }

        Participation participation = participationRepository
                .findById(payment.getParticipationId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Participation not found"));

        if (!participation.getUserId().equals(userId)) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN, "Access denied");
        }

        if (razorpayPaymentId.equals(payment.getTransactionId())
                && "CAPTURED".equalsIgnoreCase(payment.getPaymentStatus())) {
            return payment;
        }

        if (payment.getTransactionId() != null
                || !"PENDING".equalsIgnoreCase(payment.getPaymentStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Payment already processed");
        }

        if (!"PENDING".equalsIgnoreCase(participation.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Participation is not pending");
        }

        Campaign campaign = campaignRepository
                .findByIdForUpdate(participation.getCampaignId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Campaign not found"));

        LocalDateTime capturedTime = LocalDateTime.now();

        CampaignRound round = null;

        if (participation.getRoundId() != null) {
            round = campaignRoundRepository
                    .findByIdForUpdate(participation.getRoundId())
                    .orElse(null);
        }

        boolean roundOpen =
                round != null
                && round.getCampaignId().equals(campaign.getId())
                && "RUNNING".equalsIgnoreCase(round.getRoundStatus())
                && !round.isEntriesLocked()
                && round.getEndsAt() != null
                && round.getEndsAt().isAfter(capturedTime)
                && !campaign.isEntriesLocked()
                && "ACTIVE".equalsIgnoreCase(campaign.getStatus());

        // Record the real captured payment, but do not qualify a late entry.
        payment.setTransactionId(razorpayPaymentId);
        payment.setPaymentStatus("CAPTURED");
        payment.setCapturedAt(capturedTime);

        if (!roundOpen) {

            boolean currentRound =
                    round != null
                    && campaign.getRoundStartedAt() != null
                    && campaign.getRoundEndsAt() != null
                    && round.getStartedAt().equals(campaign.getRoundStartedAt())
                    && round.getEndsAt().equals(campaign.getRoundEndsAt());

            if (currentRound) {
                if ("RUNNING".equalsIgnoreCase(round.getRoundStatus())) {
                    round.setEntriesLocked(true);
                    round.setRoundStatus("LOCKED");
                    round.setEndedAt(capturedTime);
                    campaignRoundRepository.save(round);
                }

                campaign.setEntriesLocked(true);
                campaignRepository.save(campaign);
            }

            paymentRepository.save(payment);

            return payment;
        }

        // Only payments captured during an open round count toward the target.
        campaign.setCollectedAmount(
                campaign.getCollectedAmount().add(payment.getAmount()));

        participation.setStatus("PAID");

        if (campaign.getCollectedAmount()
                .compareTo(campaign.getTargetAmount()) >= 0) {
            campaign.setEntriesLocked(true);

            round.setEntriesLocked(true);
            round.setRoundStatus("LOCKED");
            round.setEndedAt(capturedTime);

            campaignRoundRepository.save(round);
        }

        campaignRepository.save(campaign);
        participationRepository.save(participation);

        return paymentRepository.save(payment);
    }
}
