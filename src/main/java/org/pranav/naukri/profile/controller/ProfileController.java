package org.pranav.naukri.profile.controller;

import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.pranav.naukri.profile.dto.ProfileDto;
import org.pranav.naukri.profile.service.ProfileService;
import org.pranav.naukri.security.AuthUser;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

/** The logged-in job seeker's profile. Job seeker only: see PathsConfig.jobSeekerPaths. */
@RestController
@RequestMapping("/profile")
@RequiredArgsConstructor
public class ProfileController {

    private final ProfileService profileService;

    /** 200 with the profile, or 204 when the job seeker has not created one yet. */
    @GetMapping(version = "1.0")
    public ResponseEntity<ProfileDto> getProfile(@AuthenticationPrincipal AuthUser seeker) {
        return profileService.getProfile(seeker.id())
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.noContent().build());
    }

    /**
     * Create or update, as multipart/form-data: "profile" is a JSON string, "profilePicture"
     * (PNG/JPEG/GIF/WebP, at most 2 MB) and "resume" (PDF, at most 5 MB) are optional files.
     */
    @PostMapping(version = "1.0", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ProfileDto> saveProfile(
            @AuthenticationPrincipal AuthUser seeker,
            @RequestParam("profile") String profileJson,
            @RequestParam(value = "profilePicture", required = false) MultipartFile profilePicture,
            @RequestParam(value = "resume", required = false) MultipartFile resume) {
        return ResponseEntity.ok(profileService.saveProfile(seeker.id(), profileJson, profilePicture, resume));
    }

    @GetMapping(path = "/picture", version = "1.0")
    public void getPicture(@AuthenticationPrincipal AuthUser seeker, HttpServletResponse response) throws IOException {
        write(response, profileService.getPicture(seeker.id()));
    }

    @GetMapping(path = "/resume", version = "1.0")
    public void getResume(@AuthenticationPrincipal AuthUser seeker, HttpServletResponse response) throws IOException {
        write(response, profileService.getResume(seeker.id()));
    }

    /**
     * Written straight to the response: the UI sends "Accept: application/vnd.saharawat+json" on every
     * request, and Spring's content negotiation would refuse to answer that with an image or a PDF.
     */
    private static void write(HttpServletResponse response, ProfileService.StoredFile file) throws IOException {
        response.setContentType(file.contentType());
        response.setContentLength(file.content().length);
        response.setHeader(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.inline()
                .filename(file.fileName(), StandardCharsets.UTF_8).build().toString());
        response.setHeader(HttpHeaders.CACHE_CONTROL, "private, no-store");
        response.getOutputStream().write(file.content());
    }
}
