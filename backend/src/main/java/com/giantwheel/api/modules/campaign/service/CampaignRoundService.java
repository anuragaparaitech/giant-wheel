package com.giantwheel.api.modules.campaign.service;

import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.repository.CampaignRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CampaignRoundService {

    private final CampaignRepository campaignRepository;

    public CampaignRoundService(CampaignRepository campaignRepository) {
        this.campaignRepository = campaignRepository;
    }

    @Transactional
    public Campaign startRound(Long campaignId, Integer durationSeconds) {

        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Campaign not found"));

        if ("CANCELLED".equalsIgnoreCase(campaign.getStatus())
                || "COMPLETED".equalsIgnoreCase(campaign.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Campaign cannot start a new round");
        }

        if (!campaign.isEntriesLocked()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "A round is already running");
        }

        if (campaign.getCollectedAmount()
                .compareTo(campaign.getTargetAmount()) >= 0) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Campaign target already reached");
        }

        if (durationSeconds == null || durationSeconds < 1 || durationSeconds > 3600) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Duration must be between 1 and 3600 seconds");
        }

        LocalDateTime now = LocalDateTime.now();

        campaign.setStatus("ACTIVE");
        campaign.setRoundDurationSeconds(durationSeconds);
        campaign.setRoundStartedAt(now);
        campaign.setRoundEndsAt(now.plusSeconds(durationSeconds));
        campaign.setEntriesLocked(false);

        return campaignRepository.save(campaign);
    }

    @Transactional
    public void lockExpiredRounds() {

        LocalDateTime now = LocalDateTime.now();

        List<Campaign> campaigns =
                campaignRepository.findByStatusAndEntriesLockedFalse("ACTIVE");

        for (Campaign campaign : campaigns) {

            boolean targetReached =
                    campaign.getCollectedAmount()
                            .compareTo(campaign.getTargetAmount()) >= 0;

            boolean timerExpired =
                    campaign.getRoundEndsAt() == null
                    || !campaign.getRoundEndsAt().isAfter(now);

            if (targetReached || timerExpired) {
                campaign.setEntriesLocked(true);
                campaignRepository.save(campaign);
            }
        }
    }
}
