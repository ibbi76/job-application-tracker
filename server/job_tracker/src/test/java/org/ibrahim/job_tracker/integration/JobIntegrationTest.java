package org.ibrahim.job_tracker.integration;

import com.jayway.jsonpath.JsonPath;
import jakarta.persistence.EntityManager;
import org.ibrahim.job_tracker.models.Job;
import org.ibrahim.job_tracker.repositories.JobRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import org.springframework.transaction.annotation.Transactional;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDate;
import java.util.List;

import static org.hamcrest.Matchers.contains;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = "spring.jpa.hibernate.ddl-auto=create-drop")
@Transactional
@AutoConfigureMockMvc
@Testcontainers
class JobIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer container = new PostgreSQLContainer("postgres:17").withDatabaseName("test_database");

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JobRepository repository;

    @Autowired
    private EntityManager entityManager;

    private Job createJob() {
        return new Job(
                "Software Developer at Google",
                "hybrid",
                "applied",
                "pending",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.google.com",
                "waiting for assessment"
        );
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void shouldPersistJobWhenPostRequestIsSuccessful() throws Exception {

        String requestBody = """
                
                {
                    "jobAndCompany": "Software Developer at Google",
                    "locationType": "hybrid",
                    "applicationStatus": "applied",
                    "decisionStatus": "pending",
                    "dateApplied": "2026-10-06",
                    "followUpDate": "2026-10-13",
                    "jobLink": "www.google.com",
                    "notes": "waiting for offer"
                }
                
                """;

        MvcResult result = mockMvc.perform(post("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.jobAndCompany").value("Software Developer at Google"))
                .andExpect(jsonPath("$.applicationStatus").value("applied"))
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        Integer jobId = JsonPath.read(responseBody, "$.id");

        flushAndClear();

        assertEquals(1, repository.count());

        Job retrieved = repository.findById(jobId).orElseThrow();

        assertEquals("Software Developer at Google", retrieved.getJobAndCompany());
        assertEquals("hybrid", retrieved.getLocationType());
        assertEquals("applied", retrieved.getApplicationStatus());
        assertEquals("pending", retrieved.getDecisionStatus());
        assertEquals(LocalDate.parse("2026-10-06"), retrieved.getDateApplied());
        assertEquals(LocalDate.parse("2026-10-13"), retrieved.getFollowUpDate());
        assertEquals("www.google.com", retrieved.getJobLink());
        assertEquals("waiting for offer", retrieved.getNotes());
    }

    @Test
    void shouldReturnAllPersistedJobs() throws Exception {

        Job job1 = createJob();

        Job job2 = new Job(
                "Frontend Developer at EasyJet",
                "onsite",
                "screening",
                "pending",
                LocalDate.parse("2026-09-22"),
                LocalDate.parse("2026-09-29"),
                "www.easyjet.com",
                "waiting for interview"
        );

        Job savedOne = repository.save(job1);
        Job savedTwo = repository.save(job2);

        Integer jobOneId = savedOne.getId();
        Integer jobTwoId = savedTwo.getId();

        flushAndClear();

        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[?(@.id == %d)].jobAndCompany".formatted(jobOneId),
                        contains("Software Developer at Google")))
                .andExpect(jsonPath("$[?(@.id == %d)].jobAndCompany".formatted(jobTwoId),
                        contains("Frontend Developer at EasyJet")));
    }

    @Test
    void shouldUpdateAnExistingRecord() throws Exception {

        Job job = createJob();

        Job saved = repository.save(job);

        Integer jobId = saved.getId();

        String requestBody = """
                
                {
                    "id" : %d,
                    "jobAndCompany": "Software Developer at Google",
                    "locationType": "hybrid",
                    "applicationStatus": "inactive",
                    "decisionStatus": "declined",
                    "dateApplied": "2026-10-06",
                    "followUpDate": "2026-10-13",
                    "jobLink": "www.google.com",
                    "notes": "waiting for assessment"
                }
                
                """.formatted(jobId);

        flushAndClear();

        mockMvc.perform(put("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(jobId))
                .andExpect(jsonPath("$.applicationStatus").value("inactive"))
                .andExpect(jsonPath("$.decisionStatus").value("declined"));

        flushAndClear();

        assertEquals(1, repository.count());

        Job retrieved = repository.findById(jobId).orElseThrow();

        assertEquals("inactive", retrieved.getApplicationStatus());
        assertEquals("declined", retrieved.getDecisionStatus());
        assertEquals("hybrid", retrieved.getLocationType());

    }

    @Test
    void shouldDeleteAnExistingRecord() throws Exception {

        Job job1 = createJob();

        Job job2 = new Job(
                "Frontend Developer at EasyJet",
                "onsite",
                "screening",
                "pending",
                LocalDate.parse("2026-09-22"),
                LocalDate.parse("2026-09-29"),
                "www.easyjet.com",
                "waiting for interview"
        );

        Job savedJobOne = repository.save(job1);
        Job savedJobTwo = repository.save(job2);

        Integer jobOneId = savedJobOne.getId();
        Integer jobTwoId = savedJobTwo.getId();

        flushAndClear();

        mockMvc.perform(delete("/api/jobs/{id}", jobOneId))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        flushAndClear();

        Job retrieved = repository.findById(jobTwoId).orElseThrow();

        assertEquals(1, repository.count());
        assertTrue(repository.findById(jobOneId).isEmpty());
        assertEquals("Frontend Developer at EasyJet", retrieved.getJobAndCompany());
    }

    @Test
    void shouldNotChangeDatabaseDataForMalformedPostRequest() throws Exception {

        Job job = createJob();

        Job saved = repository.save(job);

        Integer jobId = saved.getId();

        flushAndClear();

        String malformedRequestBody = """
                
                {
                    "jobAndCompany": "Frontend Developer at EasyJet"
                    "locationType": "onsite",
                    "applicationStatus": "screening"
                    "decisionStatus": "pending",
                    "dateApplied": "2026-09-22",
                    "followUpDate": "2026-10-29"
                    "jobLink": "www.easyjet.com",
                    "notes": "waiting for interview"
                }
                
                """;

        mockMvc.perform(post("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(malformedRequestBody))
                .andExpect(status().isBadRequest());

        flushAndClear();

        Job retrieved = repository.findById(jobId).orElseThrow();

        assertEquals(1, repository.count());
        assertEquals("Software Developer at Google", retrieved.getJobAndCompany());
    }

    @Test
    void shouldCompleteFullJobLifecycle() throws Exception {

        String requestBody = """
                
                {
                    "jobAndCompany": "Software Developer at Google",
                    "locationType": "hybrid",
                    "applicationStatus": "applied",
                    "decisionStatus": "pending",
                    "dateApplied": "2026-10-06",
                    "followUpDate": "2026-10-13",
                    "jobLink": "www.google.com",
                    "notes": "waiting for offer"
                }
                
                """;

        MvcResult result = mockMvc.perform(post("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").isNumber())
                .andReturn();

        String responseBody = result.getResponse().getContentAsString();
        Integer jobId = JsonPath.read(responseBody, "$.id");

        flushAndClear();

        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(jobId))
                .andExpect(jsonPath("$[0].jobAndCompany").value("Software Developer at Google"));

        flushAndClear();

        mockMvc.perform(put("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        
                        {
                            "id": %d,
                            "jobAndCompany": "Software Developer at Google",
                            "locationType": "hybrid",
                            "applicationStatus": "inactive",
                            "decisionStatus": "declined",
                            "dateApplied": "2026-10-06",
                            "followUpDate": "2026-10-13",
                            "jobLink": "www.google.com",
                            "notes": "waiting for offer"
                        }
                        
                        """.formatted(jobId)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(jobId))
                .andExpect(jsonPath("$.applicationStatus").value("inactive"))
                .andExpect(jsonPath("$.decisionStatus").value("declined"))
                .andExpect(jsonPath("$.locationType").value("hybrid"));

        flushAndClear();

        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(jobId))
                .andExpect(jsonPath("$[0].jobAndCompany").value("Software Developer at Google"))
                .andExpect(jsonPath("$[0].applicationStatus").value("inactive"))
                .andExpect(jsonPath("$[0].decisionStatus").value("declined"))
                .andExpect(jsonPath("$[0].locationType").value("hybrid"));

        flushAndClear();

        mockMvc.perform(delete("/api/jobs/{id}", jobId))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        flushAndClear();

        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        assertEquals(0, repository.count());
    }
}
