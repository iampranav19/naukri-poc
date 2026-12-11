package org.pranav.naukri.application.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.pranav.naukri.application.dto.ApplyRequestDto;
import org.pranav.naukri.application.dto.MyApplicationDto;
import org.pranav.naukri.application.service.JobSeekerApplicationService;
import org.pranav.naukri.security.AuthUser;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/**
 * The job seeker's side of /job-applications, always for the logged-in user.
 * Job seeker only: see PathsConfig.jobSeekerPaths. The employer's side is EmployerApplicationController.
 */
@RestController
@RequestMapping("/job-applications")
@RequiredArgsConstructor
public class JobSeekerApplicationController {

    private final JobSeekerApplicationService applicationService;

    /** POST /job-applications with {"jobId": 12, "coverLetter": "..."} */
    @PostMapping(version = "1.0")
    public ResponseEntity<MyApplicationDto> apply(@AuthenticationPrincipal AuthUser seeker,
                                                  @Valid @RequestBody ApplyRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(applicationService.apply(seeker.id(), request.jobId(), request.coverLetter()));
    }

    /** DELETE /job-applications/{jobId}: withdraw the application to that job. */
    @DeleteMapping(path = "/{jobId}", version = "1.0")
    public ResponseEntity<Void> withdraw(
            @AuthenticationPrincipal AuthUser seeker,
            @PathVariable @Positive(message = "Job id must be a positive number") Long jobId) {
        applicationService.withdraw(seeker.id(), jobId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping(path = "/my-applications", version = "1.0")
    public ResponseEntity<List<MyApplicationDto>> getMyApplications(@AuthenticationPrincipal AuthUser seeker) {
        return ResponseEntity.ok(applicationService.getMyApplications(seeker.id()));
    }

    /** Just the job ids, for marking "Applied" on job lists. */
    @GetMapping(path = "/applied-job-ids", version = "1.0")
    public ResponseEntity<List<Long>> getAppliedJobIds(@AuthenticationPrincipal AuthUser seeker) {
        return ResponseEntity.ok(applicationService.getAppliedJobIds(seeker.id()));
    }

    /** GET /job-applications/check/{jobId}: true or false. */
    @GetMapping(path = "/check/{jobId}", version = "1.0")
    public ResponseEntity<Boolean> hasApplied(
            @AuthenticationPrincipal AuthUser seeker,
            @PathVariable @Positive(message = "Job id must be a positive number") Long jobId) {
        return ResponseEntity.ok(applicationService.hasApplied(seeker.id(), jobId));
    }
}
