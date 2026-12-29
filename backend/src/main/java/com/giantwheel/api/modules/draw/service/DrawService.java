package com.giantwheel.api.modules.draw.service;

import com.giantwheel.api.modules.draw.entity.Winner;
import com.giantwheel.api.modules.draw.repository.WinnerRepository;
import com.giantwheel.api.modules.participation.entity.Participation;
import com.giantwheel.api.modules.participation.repository.ParticipationRepository;
import com.giantwheel.api.modules.payment.entity.Payment;
import com.giantwheel.api.modules.payment.repository.PaymentRepository;
import com.giantwheel.api.modules.campaign.entity.CampaignRound;
import com.giantwheel.api.modules.campaign.repository.CampaignRepository;
import com.giantwheel.api.modules.campaign.repository.CampaignRoundRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class DrawService {

    private final WinnerRepository winnerRepository;
    private final ParticipationRepository participationRepository;
    private final PaymentRepository paymentRepository;
    private final CampaignRepository campaignRepository;
    private final CampaignRoundRepository campaignRoundRepository;

    private final SecureRandom secureRandom = new SecureRandom();

    public DrawService(
            WinnerRepository winnerRepository,
            ParticipationRepository participationRepository,
            PaymentRepository paymentRepository,
            CampaignRepository campaignRepository,
            CampaignRoundRepository campaignRoundRepository) {

        this.winnerRepository = winnerRepository;
        this.participationRepository = participationRepository;
        this.paymentRepository = paymentRepository;
        this.campaignRepository = campaignRepository;
        this.campaignRoundRepository = campaignRoundRepository;
    }

    @Transactional
    public Winner drawWinner(Long campaignId, Long roundId) {

        if (!campaignRepository.existsById(campaignId)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Campaign not found");
        }

        CampaignRound round = campaignRoundRepository
                .findByIdForUpdate(roundId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Round not found"));

        if (!round.getCampaignId().equals(campaignId)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Round does not belong to this campaign");
        }

        if (!round.isEntriesLocked()
                || !"LOCKED".equalsIgnoreCase(round.getRoundStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Round must be locked before drawing a winner");
        }

        if (winnerRepository.findByRoundId(roundId).isPresent()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Winner has already been selected for this round");
        }

        List<Participation> eligibleParticipants =
                participationRepository.findEligibleParticipants(roundId);

        if (eligibleParticipants.isEmpty()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "No paid participants available for this round");
        }

        int selectedIndex = secureRandom.nextInt(
                eligibleParticipants.size());

        Participation selectedParticipation =
                eligibleParticipants.get(selectedIndex);



        Payment payment = paymentRepository
                .findByParticipationIdAndPaymentStatus(selectedParticipation.getId(), "CAPTURED")
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT,
                        "Captured payment not found for selected participant"));

        if (!"CAPTURED".equalsIgnoreCase(payment.getPaymentStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Selected participant payment is not captured");
        }

        Winner winner = new Winner();
        winner.setRoundId(roundId);
        winner.setCampaignId(campaignId);
        winner.setParticipationId(selectedParticipation.getId());
        winner.setUserId(selectedParticipation.getUserId());
        winner.setPaymentId(payment.getId());
        winner.setSelectedAt(LocalDateTime.now());

        Winner savedWinner = winnerRepository.save(winner);

        round.setRoundStatus("DRAWN");
        round.setEntriesLocked(true);

        if (round.getEndedAt() == null) {
            round.setEndedAt(LocalDateTime.now());
        }

        campaignRoundRepository.save(round);

        return savedWinner;
    }
}
