package com.giantwheel.api.modules.participation.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.giantwheel.api.modules.participation.entity.Participation;

public interface ParticipationRepository extends JpaRepository<Participation, Long> {

    boolean existsByCampaignIdAndUserId(Long campaignId, Long userId);
}