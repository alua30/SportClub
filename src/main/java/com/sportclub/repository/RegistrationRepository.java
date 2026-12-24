package com.sportclub.repository;

import com.sportclub.model.Registration;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RegistrationRepository extends JpaRepository<Registration, Long> {

    boolean existsByTrainingIdAndParticipantId(Long trainingId, Long participantId);

    Optional<Registration> findByTrainingIdAndParticipantId(Long trainingId, Long participantId);

    long countByTrainingId(Long trainingId);
}
