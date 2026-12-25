package com.sportclub.config;

import com.sportclub.model.Participant;
import com.sportclub.model.Training;
import com.sportclub.model.TrainingType;
import com.sportclub.repository.ParticipantRepository;
import com.sportclub.repository.TrainingRepository;
import com.sportclub.service.TrainingService;
import java.time.LocalDate;
import java.time.LocalTime;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
public class DataInitializer implements CommandLineRunner {

    private final TrainingRepository trainingRepository;
    private final ParticipantRepository participantRepository;
    private final TrainingService trainingService;

    public DataInitializer(TrainingRepository trainingRepository,
                           ParticipantRepository participantRepository,
                           TrainingService trainingService) {
        this.trainingRepository = trainingRepository;
        this.participantRepository = participantRepository;
        this.trainingService = trainingService;
    }

    @Override
    public void run(String... args) {
        if (trainingRepository.count() > 0) {
            return;
        }

        Training yoga = addTraining("Таңғы йога", "Жеңіл созылу және тыныс алу жаттығулары.",
                TrainingType.YOGA, "Бастапқы", 0, 9, 60, "Айгерим Сапарова", 2);
        Training running = addTraining("Интервалды жүгіру", "Жүгіру жолында жылдам және баяу қарқынды алмастырамыз.",
                TrainingType.CARDIO, "Орташа", 0, 18, 45, "Данияр Ахметов", 12);
        addTraining("Күш негіздері", "Отырып-тұру, жим және тарту техникасын үйренеміз.",
                TrainingType.STRENGTH, "Орташа", 1, 19, 60, "Руслан Ким", 8);
        addTraining("Велотренажер", "Велотренажердағы топтық сабақ.",
                TrainingType.CARDIO, "Бастапқы", 2, 17, 40, "Данияр Ахметов", 10);
        addTraining("Штангамен жаттығу", "Дайындығы бар қатысушыларға арналған ауыр салмақпен жұмыс.",
                TrainingType.STRENGTH, "Күрделі", 3, 20, 75, "Руслан Ким", 6);
        addTraining("Тепе-теңдік йогасы", "Тепе-теңдік пен координацияға арналған жаттығулар.",
                TrainingType.YOGA, "Күрделі", 4, 11, 60, "Айгерим Сапарова", 8);
        addTraining("Кешкі созылу", "Жұмыс күнінен кейінгі жеңіл созылу жаттығулары.",
                TrainingType.YOGA, "Бастапқы", 5, 19, 45, "Айгерим Сапарова", 10);

        Participant anna = addParticipant("Айдана", "Серікова", true);
        Participant timur = addParticipant("Тимур", "Оспанов", true);
        addParticipant("Мадина", "Ахметова", true);
        addParticipant("Ерлан", "Сейітов", false);

        trainingService.joinTraining(yoga.getId(), anna.getId());
        trainingService.joinTraining(yoga.getId(), timur.getId());
        trainingService.joinTraining(running.getId(), anna.getId());
        trainingService.markAttendance(yoga.getId(), anna.getId());
    }

    private Training addTraining(String name, String description, TrainingType type, String difficulty,
                                 int daysFromToday, int hour, int duration, String trainer, int places) {
        Training training = new Training();
        training.setName(name);
        training.setDescription(description);
        training.setTrainingType(type);
        training.setDifficultyLevel(difficulty);
        training.setDate(LocalDate.now().plusDays(daysFromToday));
        training.setStartTime(LocalTime.of(hour, 0));
        training.setDurationMin(duration);
        training.setTrainerName(trainer);
        training.setMaxParticipants(places);
        return trainingRepository.save(training);
    }

    private Participant addParticipant(String firstName, String lastName, boolean active) {
        Participant participant = new Participant();
        participant.setFirstName(firstName);
        participant.setLastName(lastName);
        participant.setMembershipActive(active);
        return participantRepository.save(participant);
    }
}
