package org.pranav.naukri.user.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.pranav.naukri.user.dto.AdminUserDto;
import org.pranav.naukri.user.dto.AssignCompanyRequestDto;
import org.pranav.naukri.user.service.AdminUserService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

/** Employer management for the admin dashboard. Admin only: see PathsConfig.adminPaths. */
@RestController
@RequestMapping("/admin/users")
@RequiredArgsConstructor
public class AdminUserController {

    private final AdminUserService adminUserService;

    /** GET /admin/users/search?email=someone@example.com */
    @GetMapping(path = "/search", version = "1.0")
    public ResponseEntity<AdminUserDto> searchByEmail(
            @RequestParam
            @NotBlank(message = "Email is required")
            @Email(message = "Email must be a valid email address") String email) {
        return ResponseEntity.ok(adminUserService.findByEmail(email));
    }

    /** GET /admin/users/employers: every employer with their assigned company (companyId/companyName null if none). */
    @GetMapping(path = "/employers", version = "1.0")
    public ResponseEntity<List<AdminUserDto>> getEmployers() {
        return ResponseEntity.ok(adminUserService.getEmployers());
    }

    @PutMapping(path = "/{userId}/elevate-to-employer", version = "1.0")
    public ResponseEntity<AdminUserDto> elevateToEmployer(
            @PathVariable @Positive(message = "User id must be a positive number") Long userId) {
        return ResponseEntity.ok(adminUserService.elevateToEmployer(userId));
    }

    @PutMapping(path = "/{userId}/assign-company", version = "1.0")
    public ResponseEntity<AdminUserDto> assignCompany(
            @PathVariable @Positive(message = "User id must be a positive number") Long userId,
            @Valid @RequestBody AssignCompanyRequestDto request) {
        return ResponseEntity.ok(adminUserService.assignCompany(userId, request.companyId()));
    }
}
