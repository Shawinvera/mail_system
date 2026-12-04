package com.mailflow.api;

import com.mailflow.api.domain.EmailMessage;
import com.mailflow.api.repository.EmailMessageRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ApiIntegrationTest {
    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private EmailMessageRepository emailRepository;

    @Test
    void filtersEmailsByCategory() throws Exception {
        mockMvc.perform(get("/api/emails").param("category", "JOB_APPLICATIONS"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(3)))
                .andExpect(jsonPath("$[0].category").value("Job applications"));
    }

    @Test
    void returnsJobApplicationsAndOverview() throws Exception {
        mockMvc.perform(get("/api/job-applications").param("status", "ASSESSMENT"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].company").value("Brightside"));

        mockMvc.perform(get("/api/overview"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEmails").value(9))
                .andExpect(jsonPath("$.activeJobApplications").value(3))
                .andExpect(jsonPath("$.upcomingInterviews").value(1));
    }

    @Test
    void marksAnEmailAsRead() throws Exception {
        EmailMessage email = emailRepository.findAll().stream()
                .filter(message -> message.getSenderName().equals("Maya Chen"))
                .findFirst()
                .orElseThrow();

        mockMvc.perform(patch("/api/emails/{id}/read", email.getId()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.unread").value(false));
    }
}
