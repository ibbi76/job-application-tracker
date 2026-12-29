package org.ibrahim.job_tracker.models;

import jakarta.persistence.*;

import java.time.LocalDate;

@Entity
@Table(name = "jobs")
public class Job {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;
    private String jobAndCompany;
    private String locationType;
    private String applicationStatus;
    private String decisionStatus;
    private LocalDate dateApplied;
    private LocalDate followUpDate;
    private String jobLink;
    private String notes;

    public Job(String jobAndCompany,
               String locationType,
               String applicationStatus,
               String decisionStatus,
               LocalDate dateApplied,
               LocalDate followUpDate,
               String jobLink,
               String notes) {

        this.jobAndCompany = jobAndCompany;
        this.locationType = locationType;
        this.applicationStatus = applicationStatus;
        this.decisionStatus = decisionStatus;
        this.dateApplied = dateApplied;
        this.followUpDate = followUpDate;
        this.jobLink = jobLink;
        this.notes = notes;
    }

    public Job () {}

    public String getJobAndCompany() {
        return jobAndCompany;
    }

    public void setJobAndCompany(String jobAndCompany) {
        this.jobAndCompany = jobAndCompany;
    }

    public String getLocationType() {
        return locationType;
    }

    public void setLocationType(String locationType) {
        this.locationType = locationType;
    }

    public String getApplicationStatus() {
        return applicationStatus;
    }

    public void setApplicationStatus(String applicationStatus) {
        this.applicationStatus = applicationStatus;
    }

    public String getDecisionStatus() {
        return decisionStatus;
    }

    public void setDecisionStatus(String decisionStatus) {
        this.decisionStatus = decisionStatus;
    }

    public LocalDate getDateApplied() {
        return dateApplied;
    }

    public void setDateApplied(LocalDate dateApplied) {
        this.dateApplied = dateApplied;
    }

    public LocalDate getFollowUpDate() {
        return followUpDate;
    }

    public void setFollowUpDate(LocalDate followUpDate) {
        this.followUpDate = followUpDate;
    }

    public String getJobLink() {
        return jobLink;
    }

    public void setJobLink(String jobLink) {
        this.jobLink = jobLink;
    }

    public String getNotes() {
        return notes;
    }

    public void setNotes(String notes) {
        this.notes = notes;
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }
}
