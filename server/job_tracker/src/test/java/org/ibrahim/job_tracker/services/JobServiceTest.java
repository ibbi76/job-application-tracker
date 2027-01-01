package org.ibrahim.job_tracker.services;

import org.ibrahim.job_tracker.dto.JobRequest;
import org.ibrahim.job_tracker.dto.JobResponse;
import org.ibrahim.job_tracker.mappers.JobMapper;
import org.ibrahim.job_tracker.models.Job;
import org.ibrahim.job_tracker.repositories.JobRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;

    private final JobMapper jobMapper = new JobMapper();

    private JobService jobService;

    @BeforeEach
    void setUp() {
        jobService = new JobService(jobRepository, jobMapper);
    }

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
    void shouldReturnAllJobsWhenJobsExist() {

        Job job1 = createJob(1);
        Job job2 = createJob(2);

        job2.setJobAndCompany("Software Developer at Amazon");
        job2.setLocationType("site");
        job2.setJobLink("www.amazon.com");
        job2.setNotes("waiting for assessment");

        JobResponse expected1 = new JobResponse(
                1,
                "Software Developer at Google",
                "hybrid",
                "applied",
                "pending",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.google.com",
                "waiting for interview");

        JobResponse expected2 = new JobResponse(
                2,
                "Software Developer at Amazon",
                "site",
                "applied",
                "pending",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.amazon.com",
                "waiting for assessment");

        List<Job> jobs = List.of(job1, job2);
        List<JobResponse> expectedResponses = List.of(expected1, expected2);

        when(jobRepository.findAll()).thenReturn(jobs);

        List<JobResponse> result = jobService.getJobs();

        assertEquals(expectedResponses, result);
        verify(jobRepository).findAll();
    }

    @Test
    void shouldReturnNoJobsWhenJobsDontExist() {

        when(jobRepository.findAll()).thenReturn(List.of());

        List<JobResponse> result = jobService.getJobs();

        assertTrue(result.isEmpty());
        verify(jobRepository).findAll();
    }

    @Test
    void shouldReturnSavedJobWhenJobIsSaved() {

        Job savedJob = createJob(1);

        ArgumentCaptor<Job> captor = ArgumentCaptor.forClass(Job.class);

        JobRequest request = new JobRequest(
                "Software Developer at Google",
                "hybrid",
                "applied",
                "pending",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.google.com",
                "waiting for interview");

        JobResponse expectedResponse = new JobResponse(
                1,
                "Software Developer at Google",
                "hybrid",
                "applied",
                "pending",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.google.com",
                "waiting for interview");

        when(jobRepository.save(any(Job.class))).thenReturn(savedJob);

        JobResponse result = jobService.saveJob(request);

        assertEquals(expectedResponse, result);
        verify(jobRepository).save(captor.capture());

        Job capturedJob = captor.getValue();

        assertNull(capturedJob.getId());
        assertEquals(request.jobAndCompany(), capturedJob.getJobAndCompany());
        assertEquals(request.locationType(), capturedJob.getLocationType());
        assertEquals(request.applicationStatus(), capturedJob.getApplicationStatus());
        assertEquals(request.decisionStatus(), capturedJob.getDecisionStatus());
        assertEquals(request.dateApplied(), capturedJob.getDateApplied());
        assertEquals(request.followUpDate(), capturedJob.getFollowUpDate());
        assertEquals(request.jobLink(), capturedJob.getJobLink());
        assertEquals(request.notes(), capturedJob.getNotes());
    }

    @Test
    void shouldReturnUpdatedJobWhenJobIsUpdated() {

        Job existingJob = createJob(1);

        JobRequest request = new JobRequest(
                "Software Developer at Google",
                "hybrid",
                "inactive",
                "declined",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.google.com",
                "failed the interview");

        JobResponse expectedResponse = new JobResponse(
                1,
                "Software Developer at Google",
                "hybrid",
                "inactive",
                "declined",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.google.com",
                "failed the interview");

        ArgumentCaptor<Job> captor = ArgumentCaptor.forClass(Job.class);

        when(jobRepository.findById(1)).thenReturn(Optional.of(existingJob));
        when(jobRepository.save(any(Job.class))).thenReturn(existingJob);

        JobResponse result = jobService.updateJob(existingJob.getId(), request);

        assertEquals(expectedResponse, result);
        verify(jobRepository).findById(1);
        verify(jobRepository).save(captor.capture());

        Job capturedJob = captor.getValue();
        assertSame(existingJob, capturedJob);

        assertEquals(1, capturedJob.getId());
        assertEquals(request.jobAndCompany(), capturedJob.getJobAndCompany());
        assertEquals(request.locationType(), capturedJob.getLocationType());
        assertEquals(request.applicationStatus(), capturedJob.getApplicationStatus());
        assertEquals(request.decisionStatus(), capturedJob.getDecisionStatus());
        assertEquals(request.dateApplied(), capturedJob.getDateApplied());
        assertEquals(request.followUpDate(), capturedJob.getFollowUpDate());
        assertEquals(request.jobLink(), capturedJob.getJobLink());
        assertEquals(request.notes(), capturedJob.getNotes());
    }

    @Test
    void shouldThrowExceptionWhenUpdatingNonExistentJob() {

        JobRequest request = new JobRequest(
                "Software Developer at Google",
                "hybrid",
                "inactive",
                "declined",
                LocalDate.parse("2026-10-06"),
                LocalDate.parse("2026-10-13"),
                "www.google.com",
                "failed the interview");

        when(jobRepository.findById(99)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> jobService.updateJob(99, request));

        verify(jobRepository).findById(99);
        verify(jobRepository, never()).save(any(Job.class));
    }

    @Test
    void shouldDeleteJobById() {
        int jobId = 1;

        when(jobRepository.existsById(jobId)).thenReturn(true);

        jobService.deleteJob(jobId);

        verify(jobRepository).existsById(jobId);
        verify(jobRepository).deleteById(jobId);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistentJob() {
        int jobId = 99;

        when(jobRepository.existsById(jobId)).thenReturn(false);

        assertThrows(
                NoSuchElementException.class,
                () -> jobService.deleteJob(jobId));

        verify(jobRepository).existsById(jobId);
        verify(jobRepository, never()).deleteById(anyInt());
    }
}
