package org.ibrahim.job_tracker.controllers;

import org.ibrahim.job_tracker.models.Job;
import org.ibrahim.job_tracker.services.JobService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public ResponseEntity<List<Job>> getJobs() {
        return ResponseEntity.ok(jobService.getJobs());
    }

    @PostMapping
    public ResponseEntity<Job> saveJob(@RequestBody Job job){
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.saveJob(job));
    }

    @PutMapping
    public ResponseEntity<Job> updateJob(@RequestBody Job job){
        return ResponseEntity.ok(jobService.updateJob(job));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJob(@PathVariable int id){
        jobService.deleteJob(id);
        return ResponseEntity.noContent().build();
    }

}