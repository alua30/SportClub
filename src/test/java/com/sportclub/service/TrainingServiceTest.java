package com.sportclub.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.sportclub.model.Participant;
import com.sportclub.model.Registration;
import com.sportclub.model.Training;
import com.sportclub.model.TrainingType;
import com.sportclub.repository.ParticipantRepository;
import com.sportclub.repository.RegistrationRepository;
import com.sportclub.repository.TrainingRepository;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

@SpringBootTest
@Transactional
class TrainingServiceTest {

    @Autowired
    private TrainingService trainingService;

    @Autowired
    private TrainingRepository trainingRepository;

    @Autowired
    private ParticipantRepository participantRepository;

    @Autowired
    private RegistrationRepository registrationRepository;

    @BeforeEach
    void clearDatabase() {
        registrationRepository.deleteAll();
        trainingRepository.deleteAll();
        participantRepository.deleteAll();
    }

    @Test
    void createsTraining() {
        Training training = createTraining("Утренняя йога", TrainingType.YOGA, "Начальный", 10);

        Training saved = trainingRepository.findById(training.getId()).orElseThrow();

        assertNotNull(saved.getId());
        assertEquals("Утренняя йога", saved.getName());
        assertEquals(60, saved.getDurationMin());
        assertEquals("Начальный", saved.getDifficultyLevel());
        assertEquals(TrainingType.YOGA, saved.getTrainingType());
    }

    @Test
    void changesDuration() {
        Training training = createTraining("Бег", TrainingType.CARDIO, "Средний", 10);

        training.setDurationMin(45);
        trainingRepository.save(training);

        assertEquals(45, trainingRepository.findById(training.getId()).orElseThrow().getDurationMin());
    }

    @Test
    void joinsWhenSpotsAreFree() {
        Training training = createTraining("Бег", TrainingType.CARDIO, "Средний", 2);
        Participant participant = createParticipant("Анна", true);

        trainingService.joinTraining(training.getId(), participant.getId());

        assertEquals(1, registrationRepository.countByTrainingId(training.getId()));
    }

    @Test
    void rejectsWhenTrainingIsFull() {
        Training training = createTraining("Бег", TrainingType.CARDIO, "Средний", 1);
        Participant first = createParticipant("Анна", true);
        Participant second = createParticipant("Иван", true);
        trainingService.joinTraining(training.getId(), first.getId());

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> trainingService.joinTraining(training.getId(), second.getId()));

        assertEquals("Свободных мест нет", error.getMessage());
        assertEquals(1, registrationRepository.countByTrainingId(training.getId()));
    }

    @Test
    void rejectsInactiveMembership() {
        Training training = createTraining("Бег", TrainingType.CARDIO, "Средний", 10);
        Participant participant = createParticipant("Олег", false);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> trainingService.joinTraining(training.getId(), participant.getId()));

        assertEquals("Членство участника неактивно", error.getMessage());
        assertEquals(0, registrationRepository.countByTrainingId(training.getId()));
    }

    @Test
    void rejectsSecondRegistration() {
        Training training = createTraining("Бег", TrainingType.CARDIO, "Средний", 10);
        Participant participant = createParticipant("Анна", true);
        trainingService.joinTraining(training.getId(), participant.getId());

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> trainingService.joinTraining(training.getId(), participant.getId()));

        assertEquals("Участник уже записан на эту тренировку", error.getMessage());
        assertEquals(1, registrationRepository.countByTrainingId(training.getId()));
    }

    @Test
    void rejectsUnknownTraining() {
        Participant participant = createParticipant("Анна", true);

        assertThrows(IllegalArgumentException.class,
                () -> trainingService.joinTraining(-1L, participant.getId()));
    }

    @Test
    void marksAttendance() {
        Training training = createTraining("Бег", TrainingType.CARDIO, "Средний", 10);
        Participant participant = createParticipant("Анна", true);
        Registration registration = trainingService.joinTraining(training.getId(), participant.getId());
        assertFalse(registration.isAttended());

        trainingService.markAttendance(training.getId(), participant.getId());

        assertTrue(registrationRepository.findById(registration.getId()).orElseThrow().isAttended());
    }

    @Test
    void doesNotMarkUnregisteredParticipant() {
        Training training = createTraining("Бег", TrainingType.CARDIO, "Средний", 10);
        Participant participant = createParticipant("Анна", true);

        assertThrows(IllegalArgumentException.class,
                () -> trainingService.markAttendance(training.getId(), participant.getId()));
    }

    @Test
    void filtersCardio() {
        checkTypeFilter(TrainingType.CARDIO, "Бег");
    }

    @Test
    void filtersStrength() {
        checkTypeFilter(TrainingType.STRENGTH, "Штанга");
    }

    @Test
    void filtersYoga() {
        checkTypeFilter(TrainingType.YOGA, "Растяжка");
    }

    @Test
    void filtersByDifficulty() {
        createTrainingsOfAllTypes();

        List<Training> result = trainingService.findTrainings(null, "Сложный");

        assertEquals(1, result.size());
        assertEquals("Штанга", result.get(0).getName());
    }

    @Test
    void returnsAllTrainingsWithoutFilter() {
        createTrainingsOfAllTypes();

        assertEquals(3, trainingService.findTrainings(null, null).size());
    }

    private void checkTypeFilter(TrainingType type, String expectedName) {
        createTrainingsOfAllTypes();

        List<Training> result = trainingService.findTrainings(type, null);

        assertEquals(1, result.size());
        assertEquals(expectedName, result.get(0).getName());
    }

    private void createTrainingsOfAllTypes() {
        createTraining("Бег", TrainingType.CARDIO, "Средний", 10);
        createTraining("Штанга", TrainingType.STRENGTH, "Сложный", 10);
        createTraining("Растяжка", TrainingType.YOGA, "Начальный", 10);
    }

    private Training createTraining(String name, TrainingType type, String difficulty, int places) {
        Training training = new Training();
        training.setName(name);
        training.setTrainingType(type);
        training.setDifficultyLevel(difficulty);
        training.setDurationMin(60);
        training.setDate(LocalDate.of(2027, 1, 15));
        training.setStartTime(LocalTime.of(10, 0));
        training.setTrainerName("Тренер");
        training.setMaxParticipants(places);
        return trainingRepository.save(training);
    }

    private Participant createParticipant(String firstName, boolean active) {
        Participant participant = new Participant();
        participant.setFirstName(firstName);
        participant.setLastName("Тестовый");
        participant.setMembershipActive(active);
        return participantRepository.save(participant);
    }
}
