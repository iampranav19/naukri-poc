package org.pranav.naukri.job.dto;

import com.fasterxml.jackson.annotation.JsonUnwrapped;
import org.pranav.naukri.company.entity.Company;
import org.pranav.naukri.job.entity.Job;

/** Every JobDto field plus the company's name and logo, for pages that show jobs from one list (My Jobs, My Applications). */
public record JobWithCompanyDto(
        @JsonUnwrapped JobDto job,
        String companyName,
        String companyLogo
) {

    public static JobWithCompanyDto from(Job job, Company company) {
        return new JobWithCompanyDto(JobDto.from(job), company.getName(), company.getLogo());
    }
}
