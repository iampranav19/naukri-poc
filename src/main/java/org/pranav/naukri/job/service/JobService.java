package org.pranav.naukri.job.service;

import lombok.RequiredArgsConstructor;
import org.pranav.naukri.company.entity.Company;
import org.pranav.naukri.company.exception.CompanyNotFoundException;
import org.pranav.naukri.company.repository.CompanyRepository;
import org.pranav.naukri.job.dto.JobDto;
import org.pranav.naukri.job.dto.JobRequestDto;
import org.pranav.naukri.job.entity.Job;
import org.pranav.naukri.job.exception.JobNotFoundException;
import org.pranav.naukri.job.repository.JobRepository;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class JobService {

    /** Newest postings first. */
    private static final Sort NEWEST_FIRST = Sort.by(Sort.Direction.DESC, "postedDate");

    private final JobRepository jobRepository;
    private final CompanyRepository companyRepository;

    /** Both filters are optional; null means "don't filter on this". */
    public List<JobDto> getJobs(Long companyId, String status) {
        List<Job> jobs;
        if (companyId != null && status != null) {
            jobs = jobRepository.findByCompanyIdAndStatus(companyId, status, NEWEST_FIRST);
        } else if (companyId != null) {
            jobs = jobRepository.findByCompanyId(companyId, NEWEST_FIRST);
        } else if (status != null) {
            jobs = jobRepository.findByStatus(status, NEWEST_FIRST);
        } else {
            jobs = jobRepository.findAll(NEWEST_FIRST);
        }
        return jobs.stream().map(JobDto::from).toList();
    }

    public JobDto getJobById(Long id) {
        return JobDto.from(findJob(id));
    }

    @Transactional
    public JobDto createJob(JobRequestDto request) {
        Job saved = jobRepository.save(request.toEntity(companyReference(request.companyId())));
        return JobDto.from(saved);
    }

    @Transactional
    public JobDto updateJob(Long id, JobRequestDto request) {
        Job job = findJob(id);
        request.applyTo(job, companyReference(request.companyId()));
        return JobDto.from(job);
    }

    @Transactional
    public void deleteJob(Long id) {
        jobRepository.delete(findJob(id));
    }

    private Job findJob(Long id) {
        return jobRepository.findById(id).orElseThrow(() -> new JobNotFoundException(id));
    }

    /** Checks the company exists without loading it (or its jobs). */
    private Company companyReference(Long companyId) {
        if (!companyRepository.existsById(companyId)) {
            throw new CompanyNotFoundException(companyId);
        }
        return companyRepository.getReferenceById(companyId);
    }
}
