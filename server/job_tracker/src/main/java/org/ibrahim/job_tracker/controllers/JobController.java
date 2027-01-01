package org.ibrahim.job_tracker.controllers;

import org.ibrahim.job_tracker.dto.JobRequest;
import org.ibrahim.job_tracker.dto.JobResponse;
import org.ibrahim.job_tracker.services.JobService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobController {

    private final JobService jobService;

    public JobController(JobService jobService) {
        this.jobService = jobService;
    }

    @GetMapping
    public ResponseEntity<List<JobResponse>> getJobs() {
        return ResponseEntity.ok(jobService.getJobs());
    }

    @PostMapping
    public ResponseEntity<JobResponse> saveJob(@RequestBody JobRequest request){
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.saveJob(request));
    }

    @PutMapping("/{id}")
    public ResponseEntity<JobResponse> updateJob(@PathVariable Integer id, @RequestBody JobRequest request){
        return ResponseEntity.ok(jobService.updateJob(id, request));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteJob(@PathVariable Integer id){
        jobService.deleteJob(id);
        return ResponseEntity.noContent().build();
    }

}