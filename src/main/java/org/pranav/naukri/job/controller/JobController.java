package org.pranav.naukri.job.controller;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.groups.Default;
import lombok.RequiredArgsConstructor;
import org.pranav.naukri.job.dto.JobDto;
import org.pranav.naukri.job.dto.JobRequestDto;
import org.pranav.naukri.job.service.JobService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Reading is public; writes are admin only (see PathsConfig.adminWritePaths). Employers use /employer/jobs. */
@RestController
@RequestMapping("/jobs")
@RequiredArgsConstructor
public class JobController {

    private final JobService jobService;

    /** GET /jobs, optionally filtered: /jobs?companyId=1&status=ACTIVE */
    @GetMapping(version = "1.0")
    public ResponseEntity<List<JobDto>> getJobs(
            @RequestParam(required = false)
            @Positive(message = "Company id must be a positive number") Long companyId,
            @RequestParam(required = false)
            @Pattern(regexp = "(?i)ACTIVE|CLOSED|DRAFT", message = "Status must be one of: ACTIVE, CLOSED, DRAFT")
            String status) {
        String normalizedStatus = status == null ? null : status.trim().toUpperCase();
        return ResponseEntity.ok(jobService.getJobs(companyId, normalizedStatus));
    }

    @GetMapping(path = "/{id}", version = "1.0")
    public ResponseEntity<JobDto> getJobById(
            @PathVariable @Positive(message = "Job id must be a positive number") Long id) {
        return ResponseEntity.ok(jobService.getJobById(id));
    }

    @PostMapping(version = "1.0")
    public ResponseEntity<JobDto> createJob(
            @Validated({Default.class, JobRequestDto.CompanyRequired.class}) @RequestBody JobRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(jobService.createJob(request));
    }

    @PutMapping(path = "/{id}", version = "1.0")
    public ResponseEntity<JobDto> updateJob(
            @PathVariable @Positive(message = "Job id must be a positive number") Long id,
            @Validated({Default.class, JobRequestDto.CompanyRequired.class}) @RequestBody JobRequestDto request) {
        return ResponseEntity.ok(jobService.updateJob(id, request));
    }

    @DeleteMapping(path = "/{id}", version = "1.0")
    public ResponseEntity<Void> deleteJob(
            @PathVariable @Positive(message = "Job id must be a positive number") Long id) {
        jobService.deleteJob(id);
        return ResponseEntity.noContent().build();
    }
}
