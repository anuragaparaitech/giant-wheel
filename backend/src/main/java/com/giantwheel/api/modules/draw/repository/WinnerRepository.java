package com.giantwheel.api.modules.draw.repository;

import com.giantwheel.api.modules.draw.entity.Winner;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface WinnerRepository extends JpaRepository<Winner, Long> {

    Optional<Winner> findByRoundId(Long roundId);

    boolean existsByParticipationId(Long participationId);
}
