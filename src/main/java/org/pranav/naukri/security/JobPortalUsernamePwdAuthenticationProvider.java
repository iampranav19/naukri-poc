package org.pranav.naukri.security;

import lombok.RequiredArgsConstructor;
import org.pranav.naukri.auth.entity.JobPortalUser;
import org.pranav.naukri.auth.repository.JobPortalUserRepository;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/** Checks an email and password against the users table. Used by /auth/login. */
@Component
@RequiredArgsConstructor
public class JobPortalUsernamePwdAuthenticationProvider implements AuthenticationProvider {

    /** One message for both cases, so the response does not reveal which emails are registered. */
    private static final String BAD_CREDENTIALS = "Invalid username or password";

    private final JobPortalUserRepository jobPortalUserRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        String username = authentication.getName();
        Object credentials = authentication.getCredentials();
        String pwd = credentials == null ? "" : credentials.toString();

        JobPortalUser user = jobPortalUserRepository.findJobPortalUserByEmail(username)
                .orElseThrow(() -> new BadCredentialsException(BAD_CREDENTIALS));
        if (!passwordEncoder.matches(pwd, user.getPasswordHash())) {
            throw new BadCredentialsException(BAD_CREDENTIALS);
        }

        String role = user.getRole().getName();
        AuthUser principal = new AuthUser(user.getId(), user.getEmail(), role);
        return UsernamePasswordAuthenticationToken.authenticated(principal, null,
                List.of(new SimpleGrantedAuthority(role)));
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return UsernamePasswordAuthenticationToken.class.isAssignableFrom(authentication);
    }
}
