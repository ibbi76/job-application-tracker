package org.ibrahim.job_tracker.repositories;

import jakarta.persistence.EntityManager;
import org.ibrahim.job_tracker.models.Job;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jdbc.test.autoconfigure.AutoConfigureTestDatabase;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest( properties = {"spring.jpa.hibernate.ddl-auto=create-drop"})
@Testcontainers
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
class JobRepositoryTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer container = new PostgreSQLContainer("postgres:17").withDatabaseName("test_database");

    @Autowired
    private JobRepository repository;

    @Autowired
    private EntityManager entityManager;

    private void createJobs() {

        Job job1 = createJob();

        Job job2 = new Job(
                "Backend Developer at Amazon",
                "remote",
                "inactive",
                "declined",
                LocalDate.parse("2026-09-21"),
                LocalDate.parse("2026-09-28"),
                "www.amazon.com",
                "waiting for assessment"
        );

        Job job3 = new Job(
                "Frontend Developer at EasyJet",
                "onsite",
                "screening",
                "pending",
                LocalDate.parse("2026-09-22"),
                LocalDate.parse("2026-09-29"),
                "www.easyjet.com",
                "waiting for interview"
        );

        Job job4 = new Job(
                "Backend Developer at Spotify",
                "hybrid",
                "screening",
                "pending",
                LocalDate.parse("2026-09-22"),
                LocalDate.parse("2026-09-29"),
                "www.spotify.com",
                "waiting for offer"
        );

        repository.saveAll(List.of(job1, job2, job3, job4));

        flushAndClear();
    }

    private Job createJob() {
        return new Job(
                "Software Developer at Google",
                "hybrid",
                "applied",
                "pending",
                LocalDate.parse("2026-09-21"),
                LocalDate.parse("2026-09-28"),
                "www.google.com",
                "waiting for interview"
        );
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void shouldSaveAndRetrieveJobWithGeneratedId() {

        Job job = createJob();

        assertNull(job.getId());

        Job saved = repository.save(job);

        assertNotNull(saved.getId());

        flushAndClear();

        Job retrieved = repository.findById(saved.getId()).orElseThrow();

        assertEquals(saved.getId(), retrieved.getId());
        assertEquals("Software Developer at Google", retrieved.getJobAndCompany());
        assertEquals("hybrid", retrieved.getLocationType());
        assertEquals("applied", retrieved.getApplicationStatus());
        assertEquals("pending", retrieved.getDecisionStatus());
        assertEquals(LocalDate.parse("2026-09-21"), retrieved.getDateApplied());
        assertEquals(LocalDate.parse("2026-09-28"), retrieved.getFollowUpDate());
        assertEquals("www.google.com", retrieved.getJobLink());
        assertEquals("waiting for interview", retrieved.getNotes());
    }

    @Test
    void shouldRetrieveMultipleSavedJobs() {

        createJobs();

        List<Job> jobs = repository.findAll();

        assertEquals(4, jobs.size());

        List<String> actualJobTitles = jobs.stream().map(Job::getJobAndCompany).toList();

        List<String> expectedJobTitles = List.of(
                "Software Developer at Google",
                "Backend Developer at Amazon",
                "Frontend Developer at EasyJet",
                "Backend Developer at Spotify");

        assertTrue(actualJobTitles.containsAll(expectedJobTitles));
    }

    @Test
    void shouldReturnEmptyWhenDatabaseEmpty() {

        List<Job> retrievedJobs = repository.findAll();

        assertTrue(retrievedJobs.isEmpty());
    }

    @Test
    void shouldSaveAndUpdateAnExistingJob() {

        Job job = createJob();

        Job saved = repository.save(job);

        Integer savedId = saved.getId();

        flushAndClear();

        Job retrieved = repository.findById(savedId).orElseThrow();

        assertEquals(saved.getId(), retrieved.getId());

        retrieved.setApplicationStatus("inactive");
        retrieved.setDecisionStatus("declined");

        repository.save(retrieved);

        flushAndClear();

        Job retrievedUpdatedJob = repository.findById(savedId).orElseThrow();

        assertEquals(savedId, retrievedUpdatedJob.getId());
        assertEquals("inactive", retrievedUpdatedJob.getApplicationStatus());
        assertEquals("declined", retrievedUpdatedJob.getDecisionStatus());
        assertEquals(1, repository.count());
        assertEquals("hybrid" , retrievedUpdatedJob.getLocationType());

    }

    @Test
    void shouldDeleteAnExistingJob() {

        Job job = createJob();

        Job saved = repository.save(job);

        Integer savedId = saved.getId();

        flushAndClear();

        repository.deleteById(savedId);

        flushAndClear();

        assertTrue(repository.findById(savedId).isEmpty());
        assertEquals(0, repository.count());
    }

    @Test
    void shouldReturnEmptyForNonExistentJob() {

        assertTrue(repository.findById(1).isEmpty());
    }
}


