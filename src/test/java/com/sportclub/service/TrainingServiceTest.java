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
        Training training = createTraining("Таңғы йога", TrainingType.YOGA, "Бастапқы", 10);

        Training saved = trainingRepository.findById(training.getId()).orElseThrow();

        assertNotNull(saved.getId());
        assertEquals("Таңғы йога", saved.getName());
        assertEquals(60, saved.getDurationMin());
        assertEquals("Бастапқы", saved.getDifficultyLevel());
        assertEquals(TrainingType.YOGA, saved.getTrainingType());
    }

    @Test
    void changesDuration() {
        Training training = createTraining("Жүгіру", TrainingType.CARDIO, "Орташа", 10);

        training.setDurationMin(45);
        trainingRepository.save(training);

        assertEquals(45, trainingRepository.findById(training.getId()).orElseThrow().getDurationMin());
    }

    @Test
    void joinsWhenSpotsAreFree() {
        Training training = createTraining("Жүгіру", TrainingType.CARDIO, "Орташа", 2);
        Participant participant = createParticipant("Айдана", true);

        trainingService.joinTraining(training.getId(), participant.getId());

        assertEquals(1, registrationRepository.countByTrainingId(training.getId()));
    }

    @Test
    void rejectsWhenTrainingIsFull() {
        Training training = createTraining("Жүгіру", TrainingType.CARDIO, "Орташа", 1);
        Participant first = createParticipant("Айдана", true);
        Participant second = createParticipant("Тимур", true);
        trainingService.joinTraining(training.getId(), first.getId());

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> trainingService.joinTraining(training.getId(), second.getId()));

        assertEquals("Бос орын жоқ", error.getMessage());
        assertEquals(1, registrationRepository.countByTrainingId(training.getId()));
    }

    @Test
    void rejectsInactiveMembership() {
        Training training = createTraining("Жүгіру", TrainingType.CARDIO, "Орташа", 10);
        Participant participant = createParticipant("Ерлан", false);

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> trainingService.joinTraining(training.getId(), participant.getId()));

        assertEquals("Қатысушының мүшелігі белсенді емес", error.getMessage());
        assertEquals(0, registrationRepository.countByTrainingId(training.getId()));
    }

    @Test
    void rejectsSecondRegistration() {
        Training training = createTraining("Жүгіру", TrainingType.CARDIO, "Орташа", 10);
        Participant participant = createParticipant("Айдана", true);
        trainingService.joinTraining(training.getId(), participant.getId());

        IllegalStateException error = assertThrows(IllegalStateException.class,
                () -> trainingService.joinTraining(training.getId(), participant.getId()));

        assertEquals("Қатысушы бұл жаттығуға жазылып қойған", error.getMessage());
        assertEquals(1, registrationRepository.countByTrainingId(training.getId()));
    }

    @Test
    void rejectsUnknownTraining() {
        Participant participant = createParticipant("Айдана", true);

        assertThrows(IllegalArgumentException.class,
                () -> trainingService.joinTraining(-1L, participant.getId()));
    }

    @Test
    void marksAttendance() {
        Training training = createTraining("Жүгіру", TrainingType.CARDIO, "Орташа", 10);
        Participant participant = createParticipant("Айдана", true);
        Registration registration = trainingService.joinTraining(training.getId(), participant.getId());
        assertFalse(registration.isAttended());

        trainingService.markAttendance(training.getId(), participant.getId());

        assertTrue(registrationRepository.findById(registration.getId()).orElseThrow().isAttended());
    }

    @Test
    void doesNotMarkUnregisteredParticipant() {
        Training training = createTraining("Жүгіру", TrainingType.CARDIO, "Орташа", 10);
        Participant participant = createParticipant("Айдана", true);

        assertThrows(IllegalArgumentException.class,
                () -> trainingService.markAttendance(training.getId(), participant.getId()));
    }


    @Test
    void doesNotMarkAttendanceTwice() {
        Training training = createTraining("Жүгіру", TrainingType.CARDIO, "Орташа", 10);
        Participant participant = createParticipant("Айдана", true);
        trainingService.joinTraining(training.getId(), participant.getId());
        trainingService.markAttendance(training.getId(), participant.getId());

        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> trainingService.markAttendance(training.getId(), participant.getId()));

        assertEquals("Қатысушының қатысуы бұрын белгіленген", error.getMessage());
    }

    @Test
    void filtersCardio() {
        checkTypeFilter(TrainingType.CARDIO, "Жүгіру");
    }

    @Test
    void filtersStrength() {
        checkTypeFilter(TrainingType.STRENGTH, "Штанга");
    }

    @Test
    void filtersYoga() {
        checkTypeFilter(TrainingType.YOGA, "Созылу");
    }

    @Test
    void filtersByDifficulty() {
        createTrainingsOfAllTypes();

        List<Training> result = trainingService.findTrainings(null, "Күрделі");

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
        createTraining("Жүгіру", TrainingType.CARDIO, "Орташа", 10);
        createTraining("Штанга", TrainingType.STRENGTH, "Күрделі", 10);
        createTraining("Созылу", TrainingType.YOGA, "Бастапқы", 10);
    }

    private Training createTraining(String name, TrainingType type, String difficulty, int places) {
        Training training = new Training();
        training.setName(name);
        training.setTrainingType(type);
        training.setDifficultyLevel(difficulty);
        training.setDurationMin(60);
        training.setDate(LocalDate.of(2027, 1, 15));
        training.setStartTime(LocalTime.of(10, 0));
        training.setTrainerName("Жаттықтырушы");
        training.setMaxParticipants(places);
        return trainingRepository.save(training);
    }

    private Participant createParticipant(String firstName, boolean active) {
        Participant participant = new Participant();
        participant.setFirstName(firstName);
        participant.setLastName("Тестов");
        participant.setMembershipActive(active);
        return participantRepository.save(participant);
    }
}
