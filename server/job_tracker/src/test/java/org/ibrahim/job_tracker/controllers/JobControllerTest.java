package org.ibrahim.job_tracker.controllers;

import org.ibrahim.job_tracker.dto.JobRequest;
import org.ibrahim.job_tracker.dto.JobResponse;
import org.ibrahim.job_tracker.models.Job;
import org.ibrahim.job_tracker.services.JobService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import org.mockito.ArgumentCaptor;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(JobController.class)
class JobControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private JobService jobService;

    private JobResponse createJobResponse(Integer id, String jobAndCompany, String notes) {
        return new JobResponse(
                id,
                jobAndCompany,
                "hybrid",
                "applied",
                "pending",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.example.com",
                notes
        );
    }

    @Test
    void shouldReturnAllJobsWhenJobsExist() throws Exception {

        JobResponse job1 = createJobResponse(1, "Software Developer at Google", "waiting for interview");
        JobResponse job2 = createJobResponse(2, "Software Developer at Amazon", "waiting for assessment");

        when(jobService.getJobs()).thenReturn(List.of(job1, job2));

        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[0].jobAndCompany").value(job1.jobAndCompany()))
                .andExpect(jsonPath("$[1].jobAndCompany").value(job2.jobAndCompany()));

        verify(jobService).getJobs();
    }

    @Test
    void shouldReturnNoJobsWhenNoJobsExist() throws Exception {

        when(jobService.getJobs()).thenReturn(List.of());

        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());

        verify(jobService).getJobs();
    }

    @Test
    void shouldReturnSavedJobWhenJobIsSaved() throws Exception {

        JobRequest expectedRequest = new JobRequest(
                "Software Developer at Google",
                "hybrid",
                "applied",
                "pending",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.example.com",
                "waiting for interview"
        );

        JobResponse savedJob = createJobResponse(1, "Software Developer at Google", "waiting for interview");

        when(jobService.saveJob(any(JobRequest.class))).thenReturn(savedJob);

        mockMvc.perform(post("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        
                        {
                            "jobAndCompany": "Software Developer at Google",
                            "locationType": "hybrid",
                            "applicationStatus": "applied",
                            "decisionStatus": "pending",
                            "dateApplied": "2026-10-06",
                            "followUpDate": "2026-10-13",
                            "jobLink": "www.example.com",
                            "notes": "waiting for interview"
                        }
                        
                        """))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.jobAndCompany").value(savedJob.jobAndCompany()));

        verify(jobService).saveJob(expectedRequest);
    }

    @Test
    void shouldReturnUpdatedJobWhenJobIsUpdated() throws Exception {

        Integer jobId = 1;

        JobRequest expectedRequest = new JobRequest(
                "Software Developer at Google",
                "hybrid",
                "applied",
                "pending",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.google.com",
                "accepted offer"
        );

        JobResponse expectedResponse = createJobResponse(jobId, "Software Developer at Google", "accepted offer");

        when(jobService.updateJob(jobId, expectedRequest)).thenReturn(expectedResponse);

        mockMvc.perform(put("/api/jobs/{id}", jobId)
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        
                        {
                            "jobAndCompany": "Software Developer at Google",
                            "locationType": "hybrid",
                            "applicationStatus": "applied",
                            "decisionStatus": "pending",
                            "dateApplied": "2026-10-06",
                            "followUpDate": "2026-10-13",
                            "jobLink": "www.google.com",
                            "notes": "accepted offer"
                        }
                        
                        """))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(expectedResponse.id()))
                .andExpect(jsonPath("$.jobAndCompany").value(expectedResponse.jobAndCompany()))
                .andExpect(jsonPath("$.notes").value(expectedResponse.notes()));

        verify(jobService).updateJob(jobId, expectedRequest);
    }

    @Test
    void shouldDeleteJobById() throws Exception {

        int jobId = 1;

        mockMvc.perform(delete("/api/jobs/{id}", jobId))
                .andExpect(status().isNoContent())
                .andExpect(content().string(""));

        verify(jobService).deleteJob(1);
    }

    @Test
    void shouldReturnBadRequestWhenJsonIsMalformed() throws Exception {

        mockMvc.perform(post("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        
                        {
                            "jobAndCompany": "Google"
                            "locationType": "hybrid"
                        }
                        
                        """))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(jobService);
    }

    @Test
    void shouldReturnBadRequestWhenIdIsInvalid() throws Exception {

        char id = 'a';

        mockMvc.perform(delete("/api/jobs/{id}", id))
                .andExpect(status().isBadRequest());

        verifyNoInteractions(jobService);
    }
}

/*
"Software Developer at Google",
"hybrid",
"applied",
"pending",
LocalDate.parse("2026-10-06"),
LocalDate.parse("2026-10-13"),
"www.google.com",
"waiting for interview"
*/