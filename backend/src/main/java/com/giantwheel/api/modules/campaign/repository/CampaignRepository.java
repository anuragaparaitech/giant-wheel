package com.giantwheel.api.modules.campaign.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.giantwheel.api.modules.campaign.entity.Campaign;

import jakarta.persistence.LockModeType;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {

    // Locks the row so a campaign cannot be drawn twice
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select c from Campaign c where c.id = :id")
    Optional<Campaign> findByIdForUpdate(@Param("id") Long id);
}