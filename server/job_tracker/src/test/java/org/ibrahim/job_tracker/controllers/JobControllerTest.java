package org.ibrahim.job_tracker.controllers;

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

    private Job createJob(Integer id) {
        Job job = new Job(
                "Software Developer at Google",
                "hybrid",
                "applied",
                "pending",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.google.com",
                "waiting for interview");

        job.setId(id);

        return job;
    }

    @Test
    void shouldReturnAllJobsWhenJobsExist() throws Exception {

        Job job1 = createJob(1);
        Job job2 = createJob(2);

        job2.setJobAndCompany("Software Developer at Amazon");
        job2.setLocationType("site");
        job2.setJobLink("www.amazon.com");
        job2.setNotes("waiting for assessment");

        when(jobService.getJobs()).thenReturn(List.of(job1, job2));

        mockMvc.perform(get("/api/jobs"))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[0].jobAndCompany").value("Software Developer at Google"))
                .andExpect(jsonPath("$[1].jobAndCompany").value("Software Developer at Amazon"));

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

        Job savedJob = createJob(1);

        ArgumentCaptor<Job> jobCaptor = ArgumentCaptor.forClass(Job.class);

        when(jobService.saveJob(any(Job.class))).thenReturn(savedJob);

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
                            "jobLink": "www.google.com",
                            "notes": "waiting for interview"
                        }
                        
                        """))
                .andExpect(status().isCreated())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.jobAndCompany").value("Software Developer at Google"));

        verify(jobService).saveJob(jobCaptor.capture());

        Job capturedJob = jobCaptor.getValue();

        assertEquals("Software Developer at Google", capturedJob.getJobAndCompany());
        assertEquals("hybrid", capturedJob.getLocationType());
        assertEquals("applied", capturedJob.getApplicationStatus());
        assertEquals(LocalDate.parse("2026-10-06"), capturedJob.getDateApplied());
        assertNull(capturedJob.getId());
    }

    @Test
    void shouldReturnUpdatedJobWhenJobIsUpdated() throws Exception {

        Job updatedJob = createJob(1);
        updatedJob.setNotes("waiting for offer");

        ArgumentCaptor<Job> jobCaptor = ArgumentCaptor.forClass(Job.class);

        when(jobService.updateJob(any(Job.class))).thenReturn(updatedJob);

        mockMvc.perform(put("/api/jobs")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                        
                        {
                            "id": 1,
                            "jobAndCompany": "Software Developer at Google",
                            "locationType": "hybrid",
                            "applicationStatus": "applied",
                            "decisionStatus": "pending",
                            "dateApplied": "2026-10-06",
                            "followUpDate": "2026-10-13",
                            "jobLink": "www.google.com",
                            "notes": "waiting for offer"
                        }
                        
                        """))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.jobAndCompany").value("Software Developer at Google"))
                .andExpect(jsonPath("$.notes").value("waiting for offer"));

        verify(jobService).updateJob(jobCaptor.capture());

        Job capturedJob = jobCaptor.getValue();

        assertEquals("Software Developer at Google", capturedJob.getJobAndCompany());
        assertEquals("hybrid", capturedJob.getLocationType());
        assertEquals("waiting for offer", capturedJob.getNotes());
        assertEquals(1, capturedJob.getId());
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
