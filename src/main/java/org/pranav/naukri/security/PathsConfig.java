package org.pranav.naukri.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

/**
 * Which URLs need a JWT. Paths are full request paths, so they include the /naukri/api prefix
 * that WebConfig adds to every controller.
 */
@Configuration
public class PathsConfig {

    public static final String API = "/naukri/api";

    /** Open to everyone, for any HTTP method. */
    @Bean(name = "publicPaths")
    public List<String> publicPaths() {
        return List.of(
                API + "/auth/login",
                API + "/auth/register",
                API + "/csrf-token",
                // Swagger UI and the OpenAPI document
                API + "/swagger-ui.html",
                API + "/swagger-ui/**",
                API + "/v3/api-docs/**",
                "/swagger-ui/**",
                "/v3/api-docs/**",
                "/webjars/**",
                "/h2-console/**",
                // Spring Boot's error page: without it every error on a secured path would turn into 401
                "/error"
        );
    }

    /** Open to everyone for GET only: browsing companies and jobs. Changing them is admin only. */
    @Bean(name = "publicGetPaths")
    public List<String> publicGetPaths() {
        return List.of(
                API + "/companies",
                API + "/companies/**",
                API + "/jobs",
                API + "/jobs/**"
        );
    }

    /** Open to everyone for POST only: the public contact form. Reading messages is under /admin. */
    @Bean(name = "publicPostPaths")
    public List<String> publicPostPaths() {
        return List.of(
                API + "/contacts"
        );
    }

    /** Need a JWT with ROLE_ADMIN. */
    @Bean(name = "adminPaths")
    public List<String> adminPaths() {
        return List.of(
                API + "/admin/**"
        );
    }

    /** Need a JWT with ROLE_ADMIN for POST/PUT/PATCH/DELETE; reading them is public (publicGetPaths). */
    @Bean(name = "adminWritePaths")
    public List<String> adminWritePaths() {
        return List.of(
                API + "/companies",
                API + "/companies/**",
                API + "/jobs",
                API + "/jobs/**"
        );
    }

    /** Need a JWT with ROLE_EMPLOYER: an employer managing their own company's jobs and applicants. */
    @Bean(name = "employerPaths")
    public List<String> employerPaths() {
        return List.of(
                API + "/employer/**",
                // The employer's side of /job-applications; the rest of it is for job seekers.
                API + "/job-applications/job/**",
                API + "/job-applications/company-applications",
                API + "/job-applications/*/status"
        );
    }

    /**
     * Need a JWT with ROLE_JOB_SEEKER: the seeker's side of /job-applications, and /profile. Matched after employerPaths,
     * so the employer's /job-applications/company-applications is not caught by "/job-applications/*".
     */
    @Bean(name = "jobSeekerPaths")
    public List<String> jobSeekerPaths() {
        return List.of(
                API + "/job-applications",
                API + "/job-applications/*",
                API + "/job-applications/check/**",
                API + "/profile",
                API + "/profile/**",
                API + "/saved-jobs",
                API + "/saved-jobs/**"
        );
    }

    /** Everything else under the API needs a valid JWT. */
    @Bean(name = "securedPaths")
    public List<String> securedPaths() {
        return List.of(
                API + "/**"
        );
    }
}
