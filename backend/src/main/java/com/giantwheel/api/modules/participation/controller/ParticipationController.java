package com.giantwheel.api.modules.participation.controller;

import com.giantwheel.api.modules.participation.dto.JoinCampaignRequest;
import com.giantwheel.api.modules.participation.entity.Participation;
import com.giantwheel.api.modules.participation.repository.ParticipationRepository;
import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.entity.CampaignRound;
import com.giantwheel.api.modules.campaign.entity.ContributionTier;
import com.giantwheel.api.modules.campaign.repository.CampaignRepository;
import com.giantwheel.api.modules.campaign.repository.CampaignRoundRepository;
import com.giantwheel.api.modules.campaign.repository.ContributionTierRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/participations")
public class ParticipationController {

    private final ParticipationRepository participationRepository;
    private final CampaignRepository campaignRepository;
    private final CampaignRoundRepository campaignRoundRepository;
    private final ContributionTierRepository tierRepository;

    public ParticipationController(
            ParticipationRepository participationRepository,
            CampaignRepository campaignRepository,
            CampaignRoundRepository campaignRoundRepository,
            ContributionTierRepository tierRepository) {

        this.participationRepository = participationRepository;
        this.campaignRepository = campaignRepository;
        this.campaignRoundRepository = campaignRoundRepository;
        this.tierRepository = tierRepository;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public Participation joinCampaign(
            @RequestBody JoinCampaignRequest request,
            Authentication authentication) {

        if (request.getCampaignId() == null || request.getTierId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Campaign ID and Tier ID are required");
        }

        Long userId;

        try {
            userId = Long.parseLong(authentication.getName());
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid user token");
        }

        Campaign campaign = campaignRepository
                .findByIdForUpdate(request.getCampaignId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Campaign not found"));

        if (!"ACTIVE".equalsIgnoreCase(campaign.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Campaign is not active");
        }

        if (campaign.getCollectedAmount()
                .compareTo(campaign.getTargetAmount()) >= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Campaign target reached");
        }

        if (campaign.isEntriesLocked()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Campaign entries are locked");
        }

        LocalDateTime now = LocalDateTime.now();

        if (campaign.getRoundEndsAt() == null
                || !campaign.getRoundEndsAt().isAfter(now)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Round time expired. Entries are locked");
        }

        CampaignRound round = campaignRoundRepository
                .findTopByCampaignIdOrderByRoundNumberDesc(campaign.getId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.CONFLICT, "No active round found"));

        if (!"RUNNING".equalsIgnoreCase(round.getRoundStatus())
                || round.isEntriesLocked()
                || !round.getEndsAt().isAfter(now)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Round is not accepting entries");
        }

        ContributionTier tier = tierRepository.findById(request.getTierId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Contribution tier not found"));

        if (!tier.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Contribution tier is inactive");
        }

        Participation participation = new Participation();

        participation.setUserId(userId);
        participation.setCampaignId(campaign.getId());
        participation.setTierId(tier.getId());
        participation.setRoundId(round.getId());
        participation.setAmount(tier.getAmount());

        return participationRepository.save(participation);
    }
}
