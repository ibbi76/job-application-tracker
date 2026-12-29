package org.ibrahim.job_tracker.services;

import org.ibrahim.job_tracker.models.Job;
import org.ibrahim.job_tracker.repositories.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class JobService {

    JobRepository jobRepository;

    public JobService(JobRepository jobRepository) {
        this.jobRepository = jobRepository;
    }

    public List<Job> getJobs(){
        return jobRepository.findAll();
    }

    public Job saveJob(Job job){
        return jobRepository.save(job);
    }

    public Job updateJob(Job job){
        return jobRepository.save(job);
    }

    public void deleteJob(int id){
        jobRepository.deleteById(id);
    }
}
