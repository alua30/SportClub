package com.sportclub.service;

import com.sportclub.model.Participant;
import com.sportclub.model.Registration;
import com.sportclub.model.Training;
import com.sportclub.repository.ParticipantRepository;
import com.sportclub.repository.RegistrationRepository;
import com.sportclub.repository.TrainingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TrainingService {

    private final TrainingRepository trainingRepository;
    private final ParticipantRepository participantRepository;
    private final RegistrationRepository registrationRepository;

    public TrainingService(TrainingRepository trainingRepository,
                           ParticipantRepository participantRepository,
                           RegistrationRepository registrationRepository) {
        this.trainingRepository = trainingRepository;
        this.participantRepository = participantRepository;
        this.registrationRepository = registrationRepository;
    }

    public boolean canJoin(Training training, Participant participant) {
        return !registrationRepository.existsByTrainingIdAndParticipantId(training.getId(), participant.getId());
    }
}
