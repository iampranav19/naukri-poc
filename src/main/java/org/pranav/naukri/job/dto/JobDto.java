package org.pranav.naukri.job.dto;

import org.pranav.naukri.job.entity.Job;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record JobDto(
        Long id,
        String title,
        Long companyId,
        String location,
        String workType,
        String jobType,
        String category,
        String experienceLevel,
        BigDecimal salaryMin,
        BigDecimal salaryMax,
        String salaryCurrency,
        String salaryPeriod,
        String description,
        List<String> requirements,
        List<String> benefits,
        Instant postedDate,
        Instant applicationDeadline,
        Integer applicationsCount,
        Boolean featured,
        Boolean urgent,
        Boolean remote,
        String status
) {

    public static JobDto from(Job job) {
        return new JobDto(
                job.getId(),
                job.getTitle(),
                // getId() on a lazy proxy does not trigger a load
                job.getCompany() != null ? job.getCompany().getId() : null,
                job.getLocation(),
                job.getWorkType(),
                job.getJobType(),
                job.getCategory(),
                job.getExperienceLevel(),
                job.getSalaryMin(),
                job.getSalaryMax(),
                job.getSalaryCurrency(),
                job.getSalaryPeriod(),
                job.getDescription(),
                JobJson.toList(job.getRequirements()),
                JobJson.toList(job.getBenefits()),
                job.getPostedDate(),
                job.getApplicationDeadline(),
                job.getApplicationsCount(),
                job.getFeatured(),
                job.getUrgent(),
                job.getRemote(),
                job.getStatus()
        );
    }
}
