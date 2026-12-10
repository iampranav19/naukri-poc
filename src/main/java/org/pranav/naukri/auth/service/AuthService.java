package org.pranav.naukri.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.pranav.naukri.auth.dto.LoginRequestDto;
import org.pranav.naukri.auth.dto.LoginResponseDto;
import org.pranav.naukri.auth.dto.RegisterRequestDto;
import org.pranav.naukri.auth.dto.UserDto;
import org.pranav.naukri.auth.entity.JobPortalUser;
import org.pranav.naukri.auth.entity.Role;
import org.pranav.naukri.auth.exception.RegistrationException;
import org.pranav.naukri.auth.repository.JobPortalUserRepository;
import org.pranav.naukri.auth.repository.RoleRepository;
import org.pranav.naukri.security.AuthUser;
import org.pranav.naukri.security.jwt.JwtUtil;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuthService {

    private final JobPortalUserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final CompromisedPasswordChecker compromisedPasswordChecker;
    private final AuthenticationManager authenticationManager;
    private final JwtUtil jwtUtil;

    /** Every self-registered account is a job seeker; employers and admins are assigned by an admin. */
    @Transactional
    public UserDto register(RegisterRequestDto request) {
        String email = normalizeEmail(request.email());
        String mobileNumber = request.mobileNumber().trim();

        Map<String, String> fieldErrors = new LinkedHashMap<>();
        if (userRepository.existsByEmail(email)) {
            fieldErrors.put("email", "An account with this email already exists");
        }
        if (userRepository.existsByMobileNumber(mobileNumber)) {
            fieldErrors.put("mobileNumber", "An account with this mobile number already exists");
        }
        if (isCompromised(request.password())) {
            fieldErrors.put("password", "This password has appeared in a data breach; choose a different one");
        }
        if (!fieldErrors.isEmpty()) {
            throw new RegistrationException(fieldErrors);
        }

        Role role = roleRepository.findByName(Role.JOB_SEEKER)
                .orElseThrow(() -> new IllegalStateException("Role " + Role.JOB_SEEKER + " is not seeded"));

        JobPortalUser user = new JobPortalUser();
        user.setName(request.name().trim());
        user.setEmail(email);
        user.setMobileNumber(mobileNumber);
        user.setPasswordHash(passwordEncoder.encode(request.password()));
        user.setRole(role);
        return UserDto.from(userRepository.save(user));
    }

    @Transactional(readOnly = true)
    public LoginResponseDto login(LoginRequestDto request) {
        String email = normalizeEmail(request.username());
        Authentication authentication = authenticationManager.authenticate(
                UsernamePasswordAuthenticationToken.unauthenticated(email, request.password()));
        AuthUser authUser = (AuthUser) authentication.getPrincipal();

        JobPortalUser user = userRepository.findById(authUser.id())
                .orElseThrow(() -> new BadCredentialsException("Invalid username or password"));
        return new LoginResponseDto("Login successful", UserDto.from(user), jwtUtil.generateToken(authUser));
    }

    @Transactional(readOnly = true)
    public UserDto getCurrentUser(AuthUser authUser) {
        return userRepository.findById(authUser.id())
                .map(UserDto::from)
                .orElseThrow(() -> new BadCredentialsException("The account for this token no longer exists"));
    }

    /**
     * Asks Have I Been Pwned (only the first 5 characters of the password's SHA-1 hash leave the server).
     * If the service cannot be reached, registration is allowed rather than blocked.
     */
    private boolean isCompromised(String password) {
        try {
            return compromisedPasswordChecker.check(password).isCompromised();
        } catch (RuntimeException ex) {
            log.warn("Compromised-password check unavailable, skipping it: {}", ex.getMessage());
            return false;
        }
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
