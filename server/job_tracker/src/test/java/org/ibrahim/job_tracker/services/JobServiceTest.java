package org.ibrahim.job_tracker.services;

import org.ibrahim.job_tracker.models.Job;
import org.ibrahim.job_tracker.repositories.JobRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class JobServiceTest {

    @Mock
    private JobRepository jobRepository;

    @InjectMocks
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
    void shouldReturnAllJobsWhenJobsExist() {

        Job job1 = createJob(1);
        Job job2 = createJob(2);

        job2.setJobAndCompany("Software Developer at Amazon");
        job2.setLocationType("site");
        job2.setJobLink("www.amazon.com");
        job2.setNotes("waiting for assessment");

        List<Job> jobs = List.of(job1, job2);

        when(jobRepository.findAll()).thenReturn(jobs);

        List<Job> result = jobService.getJobs();

        assertEquals(jobs, result);
        verify(jobRepository).findAll();
    }

    @Test
    void shouldReturnNoJobsWhenJobsDontExist() {

        when(jobRepository.findAll()).thenReturn(List.of());

        List<Job> result = jobService.getJobs();

        assertTrue(result.isEmpty());
        verify(jobRepository).findAll();
    }

    @Test
    void shouldReturnSavedJobWhenJobIsSaved() {

        Job inputJob = createJob(null);
        Job savedJob = createJob(1);

        when(jobRepository.save(inputJob)).thenReturn(savedJob);

        Job result = jobService.saveJob(inputJob);

        assertSame(savedJob, result);
        verify(jobRepository).save(inputJob);
    }

    @Test
    void shouldReturnUpdatedJobWhenJobIsUpdated() {

        Job inputJob = createJob(1);
        Job updatedJob = createJob(1);

        when(jobRepository.save(inputJob)).thenReturn(updatedJob);

        Job result = jobService.updateJob(inputJob);

        assertSame(updatedJob, result);
        verify(jobRepository).save(inputJob);
    }

    @Test
    void shouldDeleteJobById() {
        int jobId = 1;

        jobService.deleteJob(jobId);

        verify(jobRepository).deleteById(jobId);
    }
}
