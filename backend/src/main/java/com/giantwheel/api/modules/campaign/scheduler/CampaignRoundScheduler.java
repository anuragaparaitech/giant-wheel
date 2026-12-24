package com.giantwheel.api.modules.campaign.scheduler;

import com.giantwheel.api.modules.campaign.service.CampaignRoundService;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CampaignRoundScheduler {

    private final CampaignRoundService campaignRoundService;

    public CampaignRoundScheduler(
            CampaignRoundService campaignRoundService) {
        this.campaignRoundService = campaignRoundService;
    }

    // Check active rounds every one second
    @Scheduled(fixedDelay = 1000)
    public void checkCampaignRounds() {
        campaignRoundService.lockExpiredRounds();
    }
}