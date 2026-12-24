
package com.giantwheel.api.modules.campaign.controller;

import com.giantwheel.api.modules.campaign.dto.CreateCampaignRequest;
import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.service.CampaignService;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    private final CampaignService campaignService;

    public CampaignController(CampaignService campaignService) {
        this.campaignService = campaignService;
    }

    // Get all campaigns
    @GetMapping
    public List<Campaign> getAllCampaigns() {
        return campaignService.getAllCampaigns();
    }

    // Get campaign by ID
    @GetMapping("/{id}")
    public Campaign getCampaignById(@PathVariable Long id) {
        return campaignService.getCampaignById(id);
    }

    // Create campaign - Admin only
    @PostMapping("/../admin/campaigns")
    @ResponseStatus(HttpStatus.CREATED)
    public Campaign createCampaign(
            @RequestBody CreateCampaignRequest request) {
        return campaignService.createCampaign(request);
    }

    // Update campaign - Admin only
    @PutMapping("/../admin/campaigns/{id}")
    public Campaign updateCampaign(
            @PathVariable Long id,
            @RequestBody CreateCampaignRequest request) {
        return campaignService.updateCampaign(id, request);
    }

    // Cancel campaign - Admin only
    @DeleteMapping("/../admin/campaigns/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void cancelCampaign(@PathVariable Long id) {
        campaignService.cancelCampaign(id);
    }
}
