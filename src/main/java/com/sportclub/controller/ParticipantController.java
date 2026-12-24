package com.sportclub.controller;

import com.sportclub.repository.ParticipantRepository;
import com.sportclub.repository.RegistrationRepository;
import com.sportclub.service.TrainingService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class ParticipantController {

    private final TrainingService trainingService;
    private final ParticipantRepository participantRepository;
    private final RegistrationRepository registrationRepository;

    public ParticipantController(TrainingService trainingService,
                                 ParticipantRepository participantRepository,
                                 RegistrationRepository registrationRepository) {
        this.trainingService = trainingService;
        this.participantRepository = participantRepository;
        this.registrationRepository = registrationRepository;
    }

    @GetMapping("/participants")
    public String participants(Model model) {
        model.addAttribute("participants", participantRepository.findAll());
        model.addAttribute("registrations", registrationRepository.findAll());
        return "participants";
    }

    @PostMapping("/participants/attendance")
    public String markAttendance(@RequestParam Long trainingId, @RequestParam Long participantId,
                                 RedirectAttributes attributes) {
        try {
            trainingService.markAttendance(trainingId, participantId);
            attributes.addFlashAttribute("message", "Қатысу белгіленді");
        } catch (IllegalArgumentException e) {
            attributes.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/participants";
    }
}
