
package com.giantwheel.api.modules.campaign.repository;

import com.giantwheel.api.modules.campaign.entity.Campaign;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;

public interface CampaignRepository extends JpaRepository<Campaign, Long> {

    List<Campaign> findByStatusAndEntriesLockedFalse(String status);

    // Lock campaign row during payment ledger update
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT c FROM Campaign c WHERE c.id = :campaignId")
    Optional<Campaign> findByIdForUpdate(
            @Param("campaignId") Long campaignId);
}
