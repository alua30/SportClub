package com.sportclub.controller;

import com.sportclub.model.Training;
import com.sportclub.model.TrainingType;
import com.sportclub.repository.ParticipantRepository;
import com.sportclub.repository.TrainingRepository;
import com.sportclub.service.TrainingService;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class TrainingController {

    private final TrainingService trainingService;
    private final TrainingRepository trainingRepository;
    private final ParticipantRepository participantRepository;

    public TrainingController(TrainingService trainingService,
                              TrainingRepository trainingRepository,
                              ParticipantRepository participantRepository) {
        this.trainingService = trainingService;
        this.trainingRepository = trainingRepository;
        this.participantRepository = participantRepository;
    }

    @GetMapping("/trainings")
    public String trainings(@RequestParam(required = false) TrainingType type,
                            @RequestParam(required = false) String difficulty,
                            Model model) {
        List<Training> trainings = trainingService.findTrainings(type, difficulty);
        model.addAttribute("trainings", trainings);
        model.addAttribute("freeSpots", trainingService.getFreeSpots(trainings));
        model.addAttribute("types", TrainingType.values());
        model.addAttribute("difficulties", List.of("Бастапқы", "Орташа", "Күрделі"));
        model.addAttribute("selectedType", type);
        model.addAttribute("selectedDifficulty", difficulty);
        return "trainings";
    }

    @GetMapping("/trainings/{id}")
    public String training(@PathVariable Long id, Model model) {
        Training training = trainingRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
        model.addAttribute("training", training);
        model.addAttribute("freeSpots", trainingService.getFreeSpots(training));
        model.addAttribute("participants", participantRepository.findAll());
        return "training";
    }

    @PostMapping("/trainings/{id}/join")
    public String join(@PathVariable Long id, @RequestParam Long participantId, RedirectAttributes attributes) {
        try {
            trainingService.joinTraining(id, participantId);
            attributes.addFlashAttribute("message", "Қатысушы жаттығуға жазылды");
        } catch (IllegalArgumentException | IllegalStateException e) {
            attributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/trainings/" + id;
    }
}
