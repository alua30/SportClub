package com.sportclub.service;

import com.sportclub.model.Participant;
import com.sportclub.model.Registration;
import com.sportclub.model.Training;
import com.sportclub.model.TrainingType;
import com.sportclub.repository.ParticipantRepository;
import com.sportclub.repository.RegistrationRepository;
import com.sportclub.repository.TrainingRepository;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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

    public List<Training> findTrainings(TrainingType type, String difficultyLevel) {
        return trainingRepository.findAllByOrderByDateAscStartTimeAsc().stream()
                .filter(training -> type == null || training.getTrainingType() == type)
                .filter(training -> difficultyLevel == null || difficultyLevel.isBlank()
                        || difficultyLevel.equals(training.getDifficultyLevel()))
                .toList();
    }

    public boolean canJoin(Training training, Participant participant) {
        return !registrationRepository.existsByTrainingIdAndParticipantId(training.getId(), participant.getId())
                && hasFreeSpots(training)
                && participant.isMembershipActive();
    }

    public Registration joinTraining(Long trainingId, Long participantId) {
        Training training = trainingRepository.findById(trainingId)
                .orElseThrow(() -> new IllegalArgumentException("Жаттығу табылмады"));
        Participant participant = participantRepository.findById(participantId)
                .orElseThrow(() -> new IllegalArgumentException("Қатысушы табылмады"));

        if (!canJoin(training, participant)) {
            throw new IllegalStateException(getJoinError(training, participant));
        }

        Registration registration = new Registration();
        registration.setTraining(training);
        registration.setParticipant(participant);
        return registrationRepository.save(registration);
    }

    public Registration markAttendance(Long trainingId, Long participantId) {
        Registration registration = registrationRepository
                .findByTrainingIdAndParticipantId(trainingId, participantId)
                .orElseThrow(() -> new IllegalArgumentException("Қатысушы бұл жаттығуға жазылмаған"));

                if (registration.isAttended()) {
            throw new IllegalArgumentException("Қатысушының қатысуы бұрын белгіленген");
        }
        
        registration.setAttended(true);
        return registrationRepository.save(registration);
    }

    public boolean hasFreeSpots(Training training) {
        return getFreeSpots(training) > 0;
    }

    public long getFreeSpots(Training training) {
        return training.getMaxParticipants() - registrationRepository.countByTrainingId(training.getId());
    }

    public Map<Long, Long> getFreeSpots(List<Training> trainings) {
        Map<Long, Long> freeSpots = new HashMap<>();
        for (Training training : trainings) {
            freeSpots.put(training.getId(), getFreeSpots(training));
        }
        return freeSpots;
    }

    public List<Training> findUpcomingTrainings(int limit) {
        LocalDateTime now = LocalDateTime.now();
        return findTrainings(null, null).stream()
                .filter(training -> LocalDateTime.of(training.getDate(), training.getStartTime()).isAfter(now))
                .limit(limit)
                .toList();
    }

    private String getJoinError(Training training, Participant participant) {
        if (!participant.isMembershipActive()) {
            return "Қатысушының мүшелігі белсенді емес";
        }
        if (!hasFreeSpots(training)) {
            return "Бос орын жоқ";
        }
        return "Қатысушы бұл жаттығуға жазылып қойған";
    }
}
