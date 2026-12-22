package com.giantwheel.api.modules.campaign.repository;

import com.giantwheel.api.modules.campaign.entity.ContributionTier;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContributionTierRepository extends JpaRepository<ContributionTier, Long> {
}