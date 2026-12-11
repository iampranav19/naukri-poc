package org.pranav.naukri.job.service;

import lombok.RequiredArgsConstructor;
import org.pranav.naukri.company.entity.Company;
import org.pranav.naukri.job.dto.JobWithCompanyDto;
import org.pranav.naukri.job.dto.JobRequestDto;
import org.pranav.naukri.job.entity.Job;
import org.pranav.naukri.job.exception.JobNotFoundException;
import org.pranav.naukri.job.repository.JobRepository;
import org.pranav.naukri.user.service.EmployerCompanyLookup;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Jobs of the logged-in employer's company. The company always comes from the employer's account,
 * never from the request, and another company's job is reported as not found.
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EmployerJobService {

    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "postedDate");

    private final JobRepository jobRepository;
    private final EmployerCompanyLookup employerCompanyLookup;

    /** Every status, so drafts and closed jobs can be managed too. */
    public List<JobWithCompanyDto> getJobs(Long employerId) {
        Company company = companyOf(employerId);
        return jobRepository.findByCompanyId(company.getId(), NEWEST_FIRST).stream()
                .map(job -> JobWithCompanyDto.from(job, company))
                .toList();
    }

    public JobWithCompanyDto getJob(Long employerId, Long jobId) {
        Company company = companyOf(employerId);
        return JobWithCompanyDto.from(ownedJob(company, jobId), company);
    }

    @Transactional
    public JobWithCompanyDto createJob(Long employerId, JobRequestDto request) {
        Company company = companyOf(employerId);
        Job saved = jobRepository.save(request.toEntity(company));
        return JobWithCompanyDto.from(saved, company);
    }

    @Transactional
    public JobWithCompanyDto updateJob(Long employerId, Long jobId, JobRequestDto request) {
        Company company = companyOf(employerId);
        Job job = ownedJob(company, jobId);
        request.applyTo(job, company);
        return JobWithCompanyDto.from(job, company);
    }

    @Transactional
    public JobWithCompanyDto updateStatus(Long employerId, Long jobId, String status) {
        Company company = companyOf(employerId);
        Job job = ownedJob(company, jobId);
        job.setStatus(status);
        return JobWithCompanyDto.from(job, company);
    }

    @Transactional
    public void deleteJob(Long employerId, Long jobId) {
        Company company = companyOf(employerId);
        jobRepository.delete(ownedJob(company, jobId));
    }

    private Company companyOf(Long employerId) {
        return employerCompanyLookup.companyOf(employerId);
    }

    private Job ownedJob(Company company, Long jobId) {
        return jobRepository.findByIdAndCompanyId(jobId, company.getId())
                .orElseThrow(() -> new JobNotFoundException(jobId));
    }
}
