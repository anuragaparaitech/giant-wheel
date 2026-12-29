package com.giantwheel.api.modules.campaign.repository;

import com.giantwheel.api.modules.campaign.entity.CampaignRound;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.Optional;

public interface CampaignRoundRepository extends JpaRepository<CampaignRound, Long> {

    Optional<CampaignRound> findTopByCampaignIdOrderByRoundNumberDesc(Long campaignId);

    Optional<CampaignRound> findByCampaignIdAndRoundNumber(
            Long campaignId, Integer roundNumber);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM CampaignRound r WHERE r.id = :roundId")
    Optional<CampaignRound> findByIdForUpdate(@Param("roundId") Long roundId);
}
