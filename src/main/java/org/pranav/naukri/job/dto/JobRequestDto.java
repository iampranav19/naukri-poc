package org.pranav.naukri.job.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import org.pranav.naukri.company.entity.Company;
import org.pranav.naukri.job.entity.Job;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

/**
 * Body for creating or updating a job. id, postedDate, applicationsCount and audit fields
 * are set by the server. Size limits match the column sizes in jobportal-schema.sql.
 */
public record JobRequestDto(

        @NotBlank(message = "Title is required")
        @Size(max = 255, message = "Title must be at most 255 characters")
        String title,

        /** Required on /jobs (admin); ignored on /employer/jobs, where the employer's own company is used. */
        @NotNull(message = "Company id is required", groups = CompanyRequired.class)
        @Positive(message = "Company id must be a positive number")
        Long companyId,

        @NotBlank(message = "Location is required")
        @Size(max = 255, message = "Location must be at most 255 characters")
        String location,

        @NotBlank(message = "Work type is required")
        @Pattern(regexp = "On-site|Remote|Hybrid", message = "Work type must be one of: On-site, Remote, Hybrid")
        String workType,

        @NotBlank(message = "Job type is required")
        @Pattern(regexp = "Full-time|Part-time|Contract|Freelance",
                message = "Job type must be one of: Full-time, Part-time, Contract, Freelance")
        String jobType,

        @NotBlank(message = "Category is required")
        @Size(max = 100, message = "Category must be at most 100 characters")
        String category,

        @NotBlank(message = "Experience level is required")
        @Pattern(regexp = "Entry Level|Mid Level|Senior Level|Executive Level",
                message = "Experience level must be one of: Entry Level, Mid Level, Senior Level, Executive Level")
        String experienceLevel,

        @NotNull(message = "Minimum salary is required")
        @DecimalMin(value = "0", message = "Minimum salary can not be negative")
        @Digits(integer = 10, fraction = 2, message = "Minimum salary must have at most 10 digits and 2 decimals")
        BigDecimal salaryMin,

        @NotNull(message = "Maximum salary is required")
        @DecimalMin(value = "0", message = "Maximum salary can not be negative")
        @Digits(integer = 10, fraction = 2, message = "Maximum salary must have at most 10 digits and 2 decimals")
        BigDecimal salaryMax,

        @Size(max = 10, message = "Salary currency must be at most 10 characters")
        String salaryCurrency,

        @Size(max = 20, message = "Salary period must be at most 20 characters")
        String salaryPeriod,

        @NotBlank(message = "Description is required")
        @Size(min = 10, max = 10000, message = "Description must be between 10 and 10000 characters")
        String description,

        List<String> requirements,

        List<String> benefits,

        @Future(message = "Application deadline must be in the future")
        Instant applicationDeadline,

        Boolean featured,
        Boolean urgent,
        Boolean remote,

        @Pattern(regexp = "ACTIVE|CLOSED|DRAFT", message = "Status must be one of: ACTIVE, CLOSED, DRAFT")
        String status
) {

    /** Validation group for endpoints where the client picks the company. */
    public interface CompanyRequired {
    }

    @AssertTrue(message = "Maximum salary must be greater than or equal to minimum salary")
    public boolean isSalaryRangeValid() {
        return salaryMin == null || salaryMax == null || salaryMax.compareTo(salaryMin) >= 0;
    }

    public Job toEntity(Company company) {
        Job job = new Job();
        job.setPostedDate(Instant.now());
        job.setApplicationsCount(0);
        applyTo(job, company);
        return job;
    }

    /** Copies every client-editable field onto the job; optional fields fall back to the column defaults. */
    public void applyTo(Job job, Company company) {
        job.setCompany(company);
        job.setTitle(title.trim());
        job.setLocation(location.trim());
        job.setWorkType(workType);
        job.setJobType(jobType);
        job.setCategory(category.trim());
        job.setExperienceLevel(experienceLevel);
        job.setSalaryMin(salaryMin);
        job.setSalaryMax(salaryMax);
        job.setSalaryCurrency(isBlank(salaryCurrency) ? "USD" : salaryCurrency.trim().toUpperCase());
        job.setSalaryPeriod(isBlank(salaryPeriod) ? "year" : salaryPeriod.trim());
        job.setDescription(description.trim());
        job.setRequirements(JobJson.toJson(requirements));
        job.setBenefits(JobJson.toJson(benefits));
        job.setApplicationDeadline(applicationDeadline);
        job.setFeatured(Boolean.TRUE.equals(featured));
        job.setUrgent(Boolean.TRUE.equals(urgent));
        job.setRemote(Boolean.TRUE.equals(remote));
        job.setStatus(isBlank(status) ? "ACTIVE" : status);
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}
