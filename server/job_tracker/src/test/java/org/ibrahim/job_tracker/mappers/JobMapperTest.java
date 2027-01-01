package org.ibrahim.job_tracker.mappers;

import org.ibrahim.job_tracker.dto.JobRequest;
import org.ibrahim.job_tracker.dto.JobResponse;
import org.ibrahim.job_tracker.models.Job;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class JobMapperTest {

    private final JobMapper mapper = new JobMapper();

    @Test
    void shouldMapJobRequestToJobEntity() {

        JobRequest request = new JobRequest(
                "Software Developer at Google",
                "hybrid",
                "applied",
                "pending",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.google.com",
                "waiting for assessment");

        Job job = mapper.toEntity(request);

        assertNull(job.getId());
        assertEquals("Software Developer at Google", job.getJobAndCompany());
        assertEquals("hybrid", job.getLocationType());
        assertEquals("applied", job.getApplicationStatus());
        assertEquals("pending", job.getDecisionStatus());
        assertEquals(LocalDate.parse("2026-10-06"), job.getDateApplied());
        assertEquals(LocalDate.parse("2026-10-13"), job.getFollowUpDate());
        assertEquals("www.google.com", job.getJobLink());
        assertEquals("waiting for assessment", job.getNotes());
    }

    @Test
    void shouldMapJobToJobResponse() {

        Job job = new Job(
                "Software Developer at Google",
                "hybrid",
                "applied",
                "pending",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.google.com",
                "waiting for assessment"
        );

        job.setId(1);

        JobResponse expectedResponse = new JobResponse(
                1,
                "Software Developer at Google",
                "hybrid",
                "applied",
                "pending",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.google.com",
                "waiting for assessment"
        );

        JobResponse actualResponse = mapper.toResponse(job);

        assertEquals(expectedResponse, actualResponse);
    }

    @Test
    void shouldUpdateExistingJobWhilePreservingId() {

        Job job = new Job(
                "Software Developer at Google",
                "hybrid",
                "applied",
                "pending",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.google.com",
                "waiting for assessment"
        );

        job.setId(1);

        JobRequest request = new JobRequest(
                "Backend Developer at Amazon",
                "remote",
                "inactive",
                "declined",
                LocalDate.parse("2026-10-12"),
                LocalDate.parse("2026-10-19"),
                "www.amazon.com",
                "failed the interview"
        );

        mapper.updateEntity(job, request);

        assertEquals(1, job.getId());
        assertEquals("Backend Developer at Amazon", job.getJobAndCompany());
        assertEquals("remote", job.getLocationType());
        assertEquals("inactive", job.getApplicationStatus());
        assertEquals("declined", job.getDecisionStatus());
        assertEquals(LocalDate.parse("2026-10-12"), job.getDateApplied());
        assertEquals(LocalDate.parse("2026-10-19"), job.getFollowUpDate());
        assertEquals("www.amazon.com", job.getJobLink());
        assertEquals("failed the interview", job.getNotes());
    }
}