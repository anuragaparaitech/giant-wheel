package com.giantwheel.api.modules.participation.controller;

import com.giantwheel.api.modules.participation.dto.JoinCampaignRequest;
import com.giantwheel.api.modules.participation.entity.Participation;
import com.giantwheel.api.modules.participation.repository.ParticipationRepository;
import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.entity.ContributionTier;
import com.giantwheel.api.modules.campaign.repository.CampaignRepository;
import com.giantwheel.api.modules.campaign.repository.ContributionTierRepository;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDateTime;

@RestController
@RequestMapping("/api/participations")
public class ParticipationController {

    private final ParticipationRepository participationRepository;
    private final CampaignRepository campaignRepository;
    private final ContributionTierRepository tierRepository;

    public ParticipationController(
            ParticipationRepository participationRepository,
            CampaignRepository campaignRepository,
            ContributionTierRepository tierRepository) {

        this.participationRepository = participationRepository;
        this.campaignRepository = campaignRepository;
        this.tierRepository = tierRepository;
    }

    // Join an active campaign
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Participation joinCampaign(
            @RequestBody JoinCampaignRequest request,
            Authentication authentication) {

        if (request.getCampaignId() == null || request.getTierId() == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Campaign ID and Tier ID are required");
        }

        // Get logged-in user's ID
        Long userId;

        try {
            userId = Long.parseLong(authentication.getName());
        } catch (NumberFormatException e) {
            throw new ResponseStatusException(
                    HttpStatus.UNAUTHORIZED, "Invalid user token");
        }

        // Find campaign
        Campaign campaign = campaignRepository.findById(request.getCampaignId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Campaign not found"));

        // Check campaign status
        if (!"ACTIVE".equalsIgnoreCase(campaign.getStatus())) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Campaign is not active");
        }

        // Check campaign target
        if (campaign.getCollectedAmount()
                .compareTo(campaign.getTargetAmount()) >= 0) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Campaign target reached");
        }

        // Check entry lock
        if (campaign.isEntriesLocked()) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Campaign entries are locked");
        }

        // Check 10-second round timer
        if (campaign.getRoundEndsAt() == null
                || !campaign.getRoundEndsAt().isAfter(LocalDateTime.now())) {

            campaign.setEntriesLocked(true);
            campaignRepository.save(campaign);

            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Round time expired. Entries are locked");
        }

        // Find selected contribution tier
        ContributionTier tier = tierRepository.findById(request.getTierId())
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Contribution tier not found"));

        if (!tier.isActive()) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Contribution tier is inactive");
        }

        // Create participation
        Participation participation = new Participation();

        participation.setUserId(userId);
        participation.setCampaignId(campaign.getId());
        participation.setTierId(tier.getId());
        participation.setAmount(tier.getAmount());

        return participationRepository.save(participation);
    }
}