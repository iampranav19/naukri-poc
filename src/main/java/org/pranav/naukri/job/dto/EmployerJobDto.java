package org.pranav.naukri.job.dto;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import org.pranav.naukri.company.entity.Company;
import org.pranav.naukri.job.entity.Job;

/** A job as the employer's "My Jobs" page shows it: every JobDto field plus the company's name and logo. */
public record EmployerJobDto(
        @JsonUnwrapped JobDto job,
        String companyName,
        String companyLogo
) {

    public static EmployerJobDto from(Job job, Company company) {
        return new EmployerJobDto(JobDto.from(job), company.getName(), company.getLogo());
    }
}
