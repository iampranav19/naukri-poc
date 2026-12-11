package org.pranav.naukri.application.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.pranav.naukri.application.dto.ApplicationStatusRequestDto;
import org.pranav.naukri.application.dto.JobApplicationDto;
import org.pranav.naukri.application.service.EmployerApplicationService;
import org.pranav.naukri.security.AuthUser;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * The employer's side of /job-applications, limited to their own company's jobs.
 * Employer only: see PathsConfig.employerPaths.
 */
@RestController
@RequestMapping("/job-applications")
@RequiredArgsConstructor
public class EmployerApplicationController {

    private final EmployerApplicationService applicationService;

    /** GET /job-applications/job/{jobId}: applicants to one of the employer's jobs. */
    @GetMapping(path = "/job/{jobId}", version = "1.0")
    public ResponseEntity<List<JobApplicationDto>> getApplicationsForJob(
            @AuthenticationPrincipal AuthUser employer,
            @PathVariable @Positive(message = "Job id must be a positive number") Long jobId) {
        return ResponseEntity.ok(applicationService.getApplicationsForJob(employer.id(), jobId));
    }

    /** GET /job-applications/company-applications: applicants to all of the employer's jobs. */
    @GetMapping(path = "/company-applications", version = "1.0")
    public ResponseEntity<List<JobApplicationDto>> getCompanyApplications(@AuthenticationPrincipal AuthUser employer) {
        return ResponseEntity.ok(applicationService.getCompanyApplications(employer.id()));
    }

    /** PATCH /job-applications/{id}/status with {"status": "Interview", "notes": "..."} */
    @PatchMapping(path = "/{applicationId}/status", version = "1.0")
    public ResponseEntity<JobApplicationDto> updateStatus(
            @AuthenticationPrincipal AuthUser employer,
            @PathVariable @Positive(message = "Application id must be a positive number") Long applicationId,
            @Valid @RequestBody ApplicationStatusRequestDto request) {
        return ResponseEntity.ok(applicationService.updateStatus(
                employer.id(), applicationId, request.status(), request.notes()));
    }
}
