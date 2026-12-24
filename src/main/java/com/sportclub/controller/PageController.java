package com.sportclub.controller;

import com.sportclub.model.Training;
import com.sportclub.repository.ParticipantRepository;
import com.sportclub.repository.RegistrationRepository;
import com.sportclub.repository.TrainingRepository;
import com.sportclub.service.TrainingService;
import java.time.LocalDate;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    private final TrainingService trainingService;
    private final TrainingRepository trainingRepository;
    private final ParticipantRepository participantRepository;
    private final RegistrationRepository registrationRepository;

    public PageController(TrainingService trainingService,
                          TrainingRepository trainingRepository,
                          ParticipantRepository participantRepository,
                          RegistrationRepository registrationRepository) {
        this.trainingService = trainingService;
        this.trainingRepository = trainingRepository;
        this.participantRepository = participantRepository;
        this.registrationRepository = registrationRepository;
    }

    @GetMapping("/")
    public String home(Model model) {
        List<Training> trainings = trainingService.findUpcomingTrainings(4);
        model.addAttribute("todayCount", trainingRepository.countByDate(LocalDate.now()));
        model.addAttribute("participantCount", participantRepository.count());
        model.addAttribute("registrationCount", registrationRepository.count());
        model.addAttribute("trainings", trainings);
        model.addAttribute("freeSpots", trainingService.getFreeSpots(trainings));
        return "index";
    }

    @GetMapping("/schedule")
    public String schedule(Model model) {
        List<Training> trainings = trainingService.findTrainings(null, null);
        model.addAttribute("trainings", trainings);
        model.addAttribute("freeSpots", trainingService.getFreeSpots(trainings));
        return "schedule";
    }

    @GetMapping("/layout")
    public String layout() {
        return "layout";
    }
}
