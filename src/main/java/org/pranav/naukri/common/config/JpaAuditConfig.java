package org.pranav.naukri.common.config;

import org.pranav.naukri.security.AuthUser;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.domain.AuditorAware;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.Optional;

@Configuration
@EnableJpaAuditing(auditorAwareRef = "auditorAware", modifyOnCreate = false)
public class JpaAuditConfig {

    public static final String SYSTEM = "SYSTEM";

    /**
     * Who is making the change, stored in created_by / updated_by.
     * A logged-in user is recorded as "USER-&lt;id&gt;": the columns hold only 20 characters, too few for
     * an email. Anonymous requests (registration, the contact form) and startup seeding record SYSTEM.
     */
    @Bean
    public AuditorAware<String> auditorAware() {
        return () -> {
            Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
            if (authentication != null && authentication.getPrincipal() instanceof AuthUser user) {
                return Optional.of("USER-" + user.id());
            }
            return Optional.of(SYSTEM);
        };
    }
}
