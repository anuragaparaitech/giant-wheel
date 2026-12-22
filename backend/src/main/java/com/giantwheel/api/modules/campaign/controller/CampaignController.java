
package com.giantwheel.api.modules.campaign.controller;

import com.giantwheel.api.modules.campaign.dto.CreateCampaignRequest;
import com.giantwheel.api.modules.campaign.entity.Campaign;
import com.giantwheel.api.modules.campaign.repository.CampaignRepository;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    private final CampaignRepository campaignRepository;

    public CampaignController(CampaignRepository campaignRepository) {
        this.campaignRepository = campaignRepository;
    }

    // Get all campaigns
    @GetMapping
    public List<Campaign> getAllCampaigns() {
        return campaignRepository.findAll();
    }

    // Create a new campaign
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Campaign createCampaign(@RequestBody CreateCampaignRequest request) {

        Campaign campaign = new Campaign();

        campaign.setName(request.getName());
        campaign.setDescription(request.getDescription());
        campaign.setTargetAmount(request.getTargetAmount());
        campaign.setStartDate(request.getStartDate());
        campaign.setEndDate(request.getEndDate());

        return campaignRepository.save(campaign);
    }
}
