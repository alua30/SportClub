package com.sportclub.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.sportclub.model.Participant;
import com.sportclub.model.Training;
import com.sportclub.model.TrainingType;
import com.sportclub.repository.ParticipantRepository;
import com.sportclub.repository.RegistrationRepository;
import com.sportclub.service.TrainingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

@SpringBootTest
@Transactional
class PagesTest {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private TrainingService trainingService;

    @Autowired
    private ParticipantRepository participantRepository;

    @Autowired
    private RegistrationRepository registrationRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    @Test
    void opensAllPages() throws Exception {
        Training training = findStrengthTraining();

        mockMvc.perform(get("/")).andExpect(status().isOk());
        mockMvc.perform(get("/schedule")).andExpect(status().isOk());
        mockMvc.perform(get("/trainings")).andExpect(status().isOk());
        mockMvc.perform(get("/trainings?type=YOGA&difficulty=")).andExpect(status().isOk());
        mockMvc.perform(get("/trainings/" + training.getId())).andExpect(status().isOk());
        mockMvc.perform(get("/participants")).andExpect(status().isOk());
        mockMvc.perform(get("/layout")).andExpect(status().isOk());
    }

    @Test
    void joinsTrainingFromPage() throws Exception {
        Training training = findStrengthTraining();
        Participant participant = findParticipant(true);

        mockMvc.perform(post("/trainings/" + training.getId() + "/join")
                        .param("participantId", participant.getId().toString()))
                .andExpect(redirectedUrl("/trainings/" + training.getId()))
                .andExpect(flash().attribute("message", "Қатысушы жаттығуға жазылды"));

        assertEquals(1, registrationRepository.countByTrainingId(training.getId()));
    }

    @Test
    void showsErrorForInactiveMembership() throws Exception {
        Training training = findStrengthTraining();
        Participant participant = findParticipant(false);

        mockMvc.perform(post("/trainings/" + training.getId() + "/join")
                        .param("participantId", participant.getId().toString()))
                .andExpect(flash().attribute("error", "Қатысушының мүшелігі белсенді емес"));

        assertEquals(0, registrationRepository.countByTrainingId(training.getId()));
    }

    @Test
    void returnsNotFoundForUnknownTraining() throws Exception {
        mockMvc.perform(get("/trainings/-1")).andExpect(status().isNotFound());
    }

    private Training findStrengthTraining() {
        return trainingService.findTrainings(TrainingType.STRENGTH, null).get(0);
    }

    private Participant findParticipant(boolean active) {
        return participantRepository.findAll().stream()
                .filter(participant -> participant.isMembershipActive() == active)
                .findFirst()
                .orElseThrow();
    }
}
