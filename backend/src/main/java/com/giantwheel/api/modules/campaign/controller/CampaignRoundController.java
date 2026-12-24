package com.giantwheel.api.modules.campaign.controller;

import com.giantwheel.api.modules.campaign.dto.StartRoundRequest;
import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.service.CampaignRoundService;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/campaigns")
public class CampaignRoundController {

    private final CampaignRoundService campaignRoundService;

    public CampaignRoundController(
            CampaignRoundService campaignRoundService) {
        this.campaignRoundService = campaignRoundService;
    }

    @PostMapping("/{id}/start-round")
    @ResponseStatus(HttpStatus.OK)
    public Campaign startRound(
            @PathVariable Long id,
            @Valid @RequestBody(required = false) StartRoundRequest request) {

        Integer durationSeconds = request == null
                ? 10
                : request.getDurationSeconds();

        return campaignRoundService.startRound(id, durationSeconds);
    }
}
