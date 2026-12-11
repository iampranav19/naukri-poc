package org.pranav.naukri.job.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.pranav.naukri.job.dto.JobWithCompanyDto;
import org.pranav.naukri.job.dto.JobRequestDto;
import org.pranav.naukri.job.dto.JobStatusRequestDto;
import org.pranav.naukri.job.service.EmployerJobService;
import org.pranav.naukri.security.AuthUser;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * Job management for the logged-in employer, limited to their own company's jobs.
 * Employer only: see PathsConfig.employerPaths. companyId in a request body is ignored.
 */
@RestController
@RequestMapping("/employer/jobs")
@RequiredArgsConstructor
public class EmployerJobController {

    private final EmployerJobService employerJobService;

    @GetMapping(version = "1.0")
    public ResponseEntity<List<JobWithCompanyDto>> getMyJobs(@AuthenticationPrincipal AuthUser employer) {
        return ResponseEntity.ok(employerJobService.getJobs(employer.id()));
    }

    @GetMapping(path = "/{id}", version = "1.0")
    public ResponseEntity<JobWithCompanyDto> getMyJob(
            @AuthenticationPrincipal AuthUser employer,
            @PathVariable @Positive(message = "Job id must be a positive number") Long id) {
        return ResponseEntity.ok(employerJobService.getJob(employer.id(), id));
    }

    @PostMapping(version = "1.0")
    public ResponseEntity<JobWithCompanyDto> postJob(
            @AuthenticationPrincipal AuthUser employer,
            @Valid @RequestBody JobRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(employerJobService.createJob(employer.id(), request));
    }

    @PutMapping(path = "/{id}", version = "1.0")
    public ResponseEntity<JobWithCompanyDto> updateJob(
            @AuthenticationPrincipal AuthUser employer,
            @PathVariable @Positive(message = "Job id must be a positive number") Long id,
            @Valid @RequestBody JobRequestDto request) {
        return ResponseEntity.ok(employerJobService.updateJob(employer.id(), id, request));
    }

    /** PATCH /employer/jobs/{id}/status with {"status": "CLOSED"} */
    @PatchMapping(path = "/{id}/status", version = "1.0")
    public ResponseEntity<JobWithCompanyDto> updateStatus(
            @AuthenticationPrincipal AuthUser employer,
            @PathVariable @Positive(message = "Job id must be a positive number") Long id,
            @Valid @RequestBody JobStatusRequestDto request) {
        return ResponseEntity.ok(employerJobService.updateStatus(employer.id(), id, request.status()));
    }

    @DeleteMapping(path = "/{id}", version = "1.0")
    public ResponseEntity<Void> deleteJob(
            @AuthenticationPrincipal AuthUser employer,
            @PathVariable @Positive(message = "Job id must be a positive number") Long id) {
        employerJobService.deleteJob(employer.id(), id);
        return ResponseEntity.noContent().build();
    }
}
