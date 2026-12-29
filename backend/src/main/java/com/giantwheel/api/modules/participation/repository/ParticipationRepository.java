package com.giantwheel.api.modules.participation.repository;

import com.giantwheel.api.modules.participation.entity.Participation;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface ParticipationRepository extends JpaRepository<Participation, Long> {

    @Query("""
        SELECT p
        FROM Participation p
        JOIN Payment pay ON pay.participationId = p.id
        WHERE p.roundId = :roundId
        AND p.status = 'PAID'
        AND pay.paymentStatus = 'CAPTURED'
        AND NOT EXISTS (
            SELECT w.id
            FROM Winner w
            WHERE w.participationId = p.id
        )
        """)
    List<Participation> findEligibleParticipants(
            @Param("roundId") Long roundId);
}
