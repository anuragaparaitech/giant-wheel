package com.giantwheel.api.modules.participation.controller;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RestController;

import com.giantwheel.api.common.exception.BadRequestException;
import com.giantwheel.api.common.exception.ResourceNotFoundException;
import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.repository.CampaignRepository;
import com.giantwheel.api.modules.participation.entity.Participation;
import com.giantwheel.api.modules.participation.repository.ParticipationRepository;

@RestController
public class DrawController {

    private final SecureRandom random = new SecureRandom();
    private final CampaignRepository campaigns;
    private final ParticipationRepository participations;

    public DrawController(CampaignRepository campaigns,
                          ParticipationRepository participations) {
        this.campaigns = campaigns;
        this.participations = participations;
    }

    @Transactional
    @PostMapping("/api/admin/campaigns/{id}/draw")
    public Map<String, String> draw(@PathVariable Long id) {
        Campaign campaign = campaigns.findByIdForUpdate(id)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign not found"));
        if (!"ACTIVE".equals(campaign.getStatus())) {
            throw new BadRequestException("Winner already drawn");
        }

        List<Participation> entries = participations.findAll(Sort.by("id"))
                .stream()
                .filter(p -> p.getCampaign().getId().equals(id))
                .toList();
        if (entries.size() < 2) {
            throw new BadRequestException("At least 2 participants are needed");
        }

        // Weights 0.5, 2.0, 5.0 become tickets 5, 20, 50
        int total = entries.stream().mapToInt(this::tickets).sum();
        int ticket = random.nextInt(total);

        Participation winner = null;
        for (Participation entry : entries) {
            ticket -= tickets(entry);
            if (ticket < 0) {
                winner = entry;
                break;
            }
        }

        campaign.setWinnerParticipationId(winner.getId());
        campaign.setDrawnAt(Instant.now());
        campaign.setStatus("COMPLETED");

        return Map.of("winner", winner.getUser().getFullName());
    }

    private int tickets(Participation p) {
        return p.getWeight().movePointRight(1).intValueExact();
    }
}