package com.giantwheel.api.modules.campaign.controller;

import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api/campaigns")
public class CampaignController {

    @GetMapping
    public List<Map<String, Object>> getAllCampaigns() {

        Map<String, Object> campaign = new HashMap<>();

        campaign.put("id", 1);
        campaign.put("name", "Giant Wheel Campaign");
        campaign.put("targetAmount", 10000);
        campaign.put("collectedAmount", 2500);
        campaign.put("status", "ACTIVE");

        return List.of(campaign);
    }
}