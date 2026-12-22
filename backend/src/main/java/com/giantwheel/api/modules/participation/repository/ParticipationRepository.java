package main.java.com.giantwheel.api.modules.participation.repository;

import com.giantwheel.api.modules.participation.entity.Participation;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ParticipationRepository extends JpaRepository<Participation, Long> {
}