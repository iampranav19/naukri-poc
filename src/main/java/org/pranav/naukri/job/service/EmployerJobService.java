package org.pranav.naukri.job.service;

import lombok.RequiredArgsConstructor;
import org.pranav.naukri.auth.entity.JobPortalUser;
import org.pranav.naukri.auth.repository.JobPortalUserRepository;
import org.pranav.naukri.common.exception.ConflictException;
import org.pranav.naukri.company.entity.Company;
import org.pranav.naukri.job.dto.EmployerJobDto;
import org.pranav.naukri.job.dto.JobRequestDto;
import org.pranav.naukri.job.entity.Job;
import org.pranav.naukri.job.exception.JobNotFoundException;
import org.pranav.naukri.job.repository.JobRepository;
import org.pranav.naukri.user.exception.UserNotFoundException;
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
    private final JobPortalUserRepository userRepository;

    /** Every status, so drafts and closed jobs can be managed too. */
    public List<EmployerJobDto> getJobs(Long employerId) {
        Company company = companyOf(employerId);
        return jobRepository.findByCompanyId(company.getId(), NEWEST_FIRST).stream()
                .map(job -> EmployerJobDto.from(job, company))
                .toList();
    }

    public EmployerJobDto getJob(Long employerId, Long jobId) {
        Company company = companyOf(employerId);
        return EmployerJobDto.from(ownedJob(company, jobId), company);
    }

    @Transactional
    public EmployerJobDto createJob(Long employerId, JobRequestDto request) {
        Company company = companyOf(employerId);
        Job saved = jobRepository.save(request.toEntity(company));
        return EmployerJobDto.from(saved, company);
    }

    @Transactional
    public EmployerJobDto updateJob(Long employerId, Long jobId, JobRequestDto request) {
        Company company = companyOf(employerId);
        Job job = ownedJob(company, jobId);
        request.applyTo(job, company);
        return EmployerJobDto.from(job, company);
    }

    @Transactional
    public EmployerJobDto updateStatus(Long employerId, Long jobId, String status) {
        Company company = companyOf(employerId);
        Job job = ownedJob(company, jobId);
        job.setStatus(status);
        return EmployerJobDto.from(job, company);
    }

    @Transactional
    public void deleteJob(Long employerId, Long jobId) {
        Company company = companyOf(employerId);
        jobRepository.delete(ownedJob(company, jobId));
    }

    private Company companyOf(Long employerId) {
        JobPortalUser employer = userRepository.findById(employerId)
                .orElseThrow(() -> new UserNotFoundException("id", employerId));
        if (employer.getCompany() == null) {
            throw new ConflictException("Your account is not linked to a company yet; ask an admin to assign one");
        }
        return employer.getCompany();
    }

    private Job ownedJob(Company company, Long jobId) {
        return jobRepository.findByIdAndCompanyId(jobId, company.getId())
                .orElseThrow(() -> new JobNotFoundException(jobId));
    }
}
