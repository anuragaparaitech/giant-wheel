package com.giantwheel.api.modules.campaign.repository;

import com.giantwheel.api.modules.campaign.entity.Campaign;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {
}