package org.pranav.naukri.auth.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.pranav.naukri.auth.dto.LoginRequestDto;
import org.pranav.naukri.auth.dto.LoginResponseDto;
import org.pranav.naukri.auth.dto.RegisterRequestDto;
import org.pranav.naukri.auth.dto.UserDto;
import org.pranav.naukri.auth.service.AuthService;
import org.pranav.naukri.security.AuthUser;
import org.pranav.naukri.security.OpenApiConfig;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping(path = "/register", version = "1.0")
    public ResponseEntity<UserDto> register(@Valid @RequestBody RegisterRequestDto request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping(path = "/login", version = "1.0")
    public ResponseEntity<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        return ResponseEntity.ok(authService.login(request));
    }

    /** The user the JWT in the Authorization header belongs to. */
    @GetMapping(path = "/me", version = "1.0")
    @SecurityRequirement(name = OpenApiConfig.BEARER_AUTH)
    public ResponseEntity<UserDto> me(@AuthenticationPrincipal AuthUser authUser) {
        return ResponseEntity.ok(authService.getCurrentUser(authUser));
    }
}
