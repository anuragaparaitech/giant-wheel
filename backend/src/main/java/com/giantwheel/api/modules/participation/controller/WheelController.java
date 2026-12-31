package com.giantwheel.api.modules.participation.controller;

import com.giantwheel.api.common.exception.ResourceNotFoundException;
import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.repository.CampaignRepository;
import com.giantwheel.api.modules.participation.entity.Participation;
import com.giantwheel.api.modules.participation.repository.ParticipationRepository;
import org.springframework.data.domain.Sort;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.List;

@RestController
public class WheelController {

    private final CampaignRepository campaigns;
    private final ParticipationRepository participations;

    public WheelController(CampaignRepository campaigns,
                           ParticipationRepository participations) {
        this.campaigns = campaigns;
        this.participations = participations;
    }

    public record Entry(String name, Integer tier, BigDecimal weight, boolean mine) {
    }

    public record Current(Long campaignId, String name, BigDecimal target, int total,
                          String status, Integer winnerIndex, List<Entry> entries) {
    }

    @GetMapping("/api/campaigns/current")
    public Current current(@AuthenticationPrincipal Jwt jwt) {
        Long userId = Long.valueOf(jwt.getSubject());

        Campaign campaign = campaigns.findAll(Sort.by(Sort.Direction.DESC, "id"))
                .stream()
                .filter(c -> "ACTIVE".equals(c.getStatus())
                        || "COMPLETED".equals(c.getStatus()))
                .findFirst()
                .orElseThrow(() -> new ResourceNotFoundException("No campaign"));

        List<Participation> list = participations.findAll(Sort.by("id"))
                .stream()
                .filter(p -> p.getCampaign().getId().equals(campaign.getId()))
                .toList();

        Integer winnerIndex = null;
        for (int i = 0; i < list.size(); i++) {
            if (list.get(i).getId().equals(campaign.getWinnerParticipationId())) {
                winnerIndex = i;
            }
        }

        List<Entry> entries = list.stream()
                .map(p -> new Entry(p.getUser().getFullName(), p.getTier(),
                        p.getWeight(), p.getUser().getId().equals(userId)))
                .toList();

        int total = entries.stream().mapToInt(Entry::tier).sum();

        return new Current(campaign.getId(), campaign.getName(),
                campaign.getTargetAmount(), total, campaign.getStatus(),
                winnerIndex, entries);
    }
}