package org.pranav.naukri.savedjob.controller;

import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.pranav.naukri.savedjob.dto.SavedJobDto;
import org.pranav.naukri.savedjob.service.SavedJobService;
import org.pranav.naukri.security.AuthUser;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** /saved-jobs, always for the logged-in user. Job seeker only: see PathsConfig.jobSeekerPaths. */
@RestController
@RequestMapping("/saved-jobs")
@RequiredArgsConstructor
public class SavedJobController {

    private final SavedJobService savedJobService;

    /** Newest first, each with its job and company. */
    @GetMapping(version = "1.0")
    public ResponseEntity<List<SavedJobDto>> getSavedJobs(@AuthenticationPrincipal AuthUser seeker) {
        return ResponseEntity.ok(savedJobService.getSavedJobs(seeker.id()));
    }

    /** Just the job ids, for marking "Saved" on job lists. */
    @GetMapping(path = "/ids", version = "1.0")
    public ResponseEntity<List<Long>> getSavedJobIds(@AuthenticationPrincipal AuthUser seeker) {
        return ResponseEntity.ok(savedJobService.getSavedJobIds(seeker.id()));
    }

    /** GET /saved-jobs/check/{jobId}: true or false. */
    @GetMapping(path = "/check/{jobId}", version = "1.0")
    public ResponseEntity<Boolean> isSaved(
            @AuthenticationPrincipal AuthUser seeker,
            @PathVariable @Positive(message = "Job id must be a positive number") Long jobId) {
        return ResponseEntity.ok(savedJobService.isSaved(seeker.id(), jobId));
    }

    /** POST /saved-jobs/{jobId}, no body. */
    @PostMapping(path = "/{jobId}", version = "1.0")
    public ResponseEntity<SavedJobDto> save(
            @AuthenticationPrincipal AuthUser seeker,
            @PathVariable @Positive(message = "Job id must be a positive number") Long jobId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(savedJobService.save(seeker.id(), jobId));
    }

    @DeleteMapping(path = "/{jobId}", version = "1.0")
    public ResponseEntity<Void> unsave(
            @AuthenticationPrincipal AuthUser seeker,
            @PathVariable @Positive(message = "Job id must be a positive number") Long jobId) {
        savedJobService.unsave(seeker.id(), jobId);
        return ResponseEntity.noContent().build();
    }
}
