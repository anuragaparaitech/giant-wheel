
package com.giantwheel.api.modules.campaign.controller;

import com.giantwheel.api.modules.campaign.dto.CreateCampaignRequest;
import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.service.CampaignService;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/campaigns")
public class AdminCampaignController {

    private final CampaignService campaignService;

    public AdminCampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    @PostMapping
    public Campaign createCampaign(@RequestBody CreateCampaignRequest request) {
        return campaignService.createCampaign(request);
    }

    @PutMapping("/{id}")
    public Campaign updateCampaign(
            @PathVariable Long id,
            @RequestBody CreateCampaignRequest request) {
        return campaignService.updateCampaign(id, request);
    }

    @DeleteMapping("/{id}")
public void cancelCampaign(@PathVariable Long id) {
    campaignService.cancelCampaign(id);
}
}
