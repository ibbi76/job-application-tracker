package org.ibrahim.job_tracker.services;

import org.ibrahim.job_tracker.dto.JobRequest;
import org.ibrahim.job_tracker.dto.JobResponse;
import org.ibrahim.job_tracker.mappers.JobMapper;
import org.ibrahim.job_tracker.models.Job;
import org.ibrahim.job_tracker.repositories.JobRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.NoSuchElementException;

@Service
public class JobService {

    private final JobRepository jobRepository;
    private final JobMapper jobMapper;

    public JobService(JobRepository jobRepository, JobMapper jobMapper) {
        this.jobRepository = jobRepository;
        this.jobMapper = jobMapper;
    }

    public List<JobResponse> getJobs(){
        List<Job> jobs = jobRepository.findAll();

        return jobs.stream().map(jobMapper::toResponse).toList();
    }

    public JobResponse saveJob(JobRequest request){
        Job job = jobMapper.toEntity(request);

        Job saved = jobRepository.save(job);

        return jobMapper.toResponse(saved);
    }

    public JobResponse updateJob(Integer id, JobRequest request){

        Job retrieved = jobRepository.findById(id).orElseThrow();

        jobMapper.updateEntity(retrieved, request);

        Job saved = jobRepository.save(retrieved);

        return jobMapper.toResponse(saved);
    }

    public void deleteJob(Integer id){
        if(!jobRepository.existsById(id)){
            throw new NoSuchElementException();
        }

        jobRepository.deleteById(id);
    }
}
