package com.giantwheel.api.modules.campaign.service;

import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.entity.CampaignRound;
import com.giantwheel.api.modules.campaign.repository.CampaignRepository;
import com.giantwheel.api.modules.campaign.repository.CampaignRoundRepository;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class CampaignRoundService {

    private final CampaignRepository campaignRepository;
    private final CampaignRoundRepository campaignRoundRepository;

    public CampaignRoundService(
            CampaignRepository campaignRepository,
            CampaignRoundRepository campaignRoundRepository) {
        this.campaignRepository = campaignRepository;
        this.campaignRoundRepository = campaignRoundRepository;
    }

    @Transactional
    public Campaign startRound(Long campaignId, Integer durationSeconds) {

        Campaign campaign = campaignRepository.findByIdForUpdate(campaignId)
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
                    HttpStatus.BAD_REQUEST,
                    "Duration must be between 1 and 3600 seconds");
        }

        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endsAt = now.plusSeconds(durationSeconds);

        Integer nextRoundNumber = campaignRoundRepository
                .findTopByCampaignIdOrderByRoundNumberDesc(campaignId)
                .map(round -> round.getRoundNumber() + 1)
                .orElse(1);

        CampaignRound round = new CampaignRound();
        round.setCampaignId(campaignId);
        round.setRoundNumber(nextRoundNumber);
        round.setStartedAt(now);
        round.setEndsAt(endsAt);
        round.setRoundStatus("RUNNING");
        round.setEntriesLocked(false);

        campaign.setStatus("ACTIVE");
        campaign.setRoundDurationSeconds(durationSeconds);
        campaign.setRoundStartedAt(now);
        campaign.setRoundEndsAt(endsAt);
        campaign.setEntriesLocked(false);

        campaignRoundRepository.save(round);

        return campaignRepository.save(campaign);
    }

    @Transactional
    public void lockExpiredRounds() {

        LocalDateTime now = LocalDateTime.now();

        List<Campaign> campaigns =
                campaignRepository.findByStatusAndEntriesLockedFalse("ACTIVE");

        for (Campaign item : campaigns) {

            // Lock campaign first to coordinate with payment verification.
            Campaign campaign = campaignRepository
                    .findByIdForUpdate(item.getId())
                    .orElse(null);

            if (campaign == null
                    || campaign.isEntriesLocked()
                    || !"ACTIVE".equalsIgnoreCase(campaign.getStatus())) {
                continue;
            }

            boolean targetReached =
                    campaign.getCollectedAmount()
                            .compareTo(campaign.getTargetAmount()) >= 0;

            boolean timerExpired =
                    campaign.getRoundEndsAt() == null
                    || !campaign.getRoundEndsAt().isAfter(now);

            if (!targetReached && !timerExpired) {
                continue;
            }

            CampaignRound latestRound = campaignRoundRepository
                    .findTopByCampaignIdOrderByRoundNumberDesc(campaign.getId())
                    .orElse(null);

            if (latestRound != null) {
                CampaignRound round = campaignRoundRepository
                        .findByIdForUpdate(latestRound.getId())
                        .orElse(null);

                if (round != null
                        && "RUNNING".equalsIgnoreCase(round.getRoundStatus())) {
                    round.setEntriesLocked(true);
                    round.setRoundStatus("LOCKED");
                    round.setEndedAt(now);
                    campaignRoundRepository.save(round);
                }
            }

            campaign.setEntriesLocked(true);
            campaignRepository.save(campaign);
        }
    }
}
