package org.ibrahim.job_tracker.mappers;

import org.ibrahim.job_tracker.dto.JobRequest;
import org.ibrahim.job_tracker.dto.JobResponse;
import org.ibrahim.job_tracker.models.Job;
import org.springframework.stereotype.Component;

@Component
public class JobMapper {

    public Job toEntity(JobRequest request) {

        return new Job(
                request.jobAndCompany(),
                request.locationType(),
                request.applicationStatus(),
                request.decisionStatus(),
                request.dateApplied(),
                request.followUpDate(),
                request.jobLink(),
                request.notes()
        );
    }

    public JobResponse toResponse(Job job) {

        return new JobResponse(
                job.getId(),
                job.getJobAndCompany(),
                job.getLocationType(),
                job.getApplicationStatus(),
                job.getDecisionStatus(),
                job.getDateApplied(),
                job.getFollowUpDate(),
                job.getJobLink(),
                job.getNotes()
        );
    }

    public void updateEntity(Job job, JobRequest request) {

        job.setJobAndCompany(request.jobAndCompany());
        job.setLocationType(request.locationType());
        job.setApplicationStatus(request.applicationStatus());
        job.setDecisionStatus(request.decisionStatus());
        job.setDateApplied(request.dateApplied());
        job.setFollowUpDate(request.followUpDate());
        job.setJobLink(request.jobLink());
        job.setNotes(request.notes());
    }
}
