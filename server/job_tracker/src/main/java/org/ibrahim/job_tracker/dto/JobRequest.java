package org.ibrahim.job_tracker.dto;

import java.time.LocalDate;

public record JobRequest(
        String jobAndCompany,
        String locationType,
        String applicationStatus,
        String decisionStatus,
        LocalDate dateApplied,
        LocalDate followUpDate,
        String jobLink,
        String notes
) {}
