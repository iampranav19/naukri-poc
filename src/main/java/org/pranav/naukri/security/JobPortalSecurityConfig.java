package org.pranav.naukri.security;

import org.pranav.naukri.security.filter.CsrfCookieFilter;
import org.pranav.naukri.security.filter.JwtTokenValidatorFilter;
import org.pranav.naukri.security.handler.JsonAccessDeniedHandler;
import org.pranav.naukri.security.handler.JsonAuthenticationEntryPoint;
import org.pranav.naukri.security.jwt.JwtProperties;
import org.pranav.naukri.security.jwt.JwtUtil;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.ProviderManager;
import org.springframework.security.authentication.password.CompromisedPasswordChecker;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.factory.PasswordEncoderFactories;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.password.HaveIBeenPwnedRestApiPasswordChecker;
import org.springframework.security.web.authentication.session.NullAuthenticatedSessionStrategy;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

import static org.springframework.security.config.Customizer.withDefaults;

/**
 * Stateless JWT security:
 * <ol>
 *   <li>POST /auth/login with email + password returns a JWT.</li>
 *   <li>Send it as "Authorization: Bearer &lt;token&gt;"; JwtTokenValidatorFilter authenticates the request.</li>
 *   <li>Every POST/PUT/PATCH/DELETE also needs the CSRF token: XSRF-TOKEN cookie value in the X-XSRF-TOKEN header.</li>
 * </ol>
 * Which paths are public is listed in {@link PathsConfig}.
 */
@Configuration
@EnableWebSecurity
@EnableConfigurationProperties(JwtProperties.class)
public class JobPortalSecurityConfig {

    private final List<String> publicPaths;
    private final List<String> publicGetPaths;
    private final List<String> publicPostPaths;
    private final List<String> adminPaths;
    private final List<String> adminWritePaths;
    private final List<String> employerPaths;
    private final List<String> jobSeekerPaths;
    private final List<String> securedPaths;

    // Explicit constructor: Lombok does not copy @Qualifier onto generated constructor parameters.
    public JobPortalSecurityConfig(@Qualifier("publicPaths") List<String> publicPaths,
                                   @Qualifier("publicGetPaths") List<String> publicGetPaths,
                                   @Qualifier("publicPostPaths") List<String> publicPostPaths,
                                   @Qualifier("adminPaths") List<String> adminPaths,
                                   @Qualifier("adminWritePaths") List<String> adminWritePaths,
                                   @Qualifier("employerPaths") List<String> employerPaths,
                                   @Qualifier("jobSeekerPaths") List<String> jobSeekerPaths,
                                   @Qualifier("securedPaths") List<String> securedPaths) {
        this.publicPaths = publicPaths;
        this.publicGetPaths = publicGetPaths;
        this.publicPostPaths = publicPostPaths;
        this.adminPaths = adminPaths;
        this.adminWritePaths = adminWritePaths;
        this.employerPaths = employerPaths;
        this.jobSeekerPaths = jobSeekerPaths;
        this.securedPaths = securedPaths;
    }

    @Bean
    SecurityFilterChain customSecurityFilterChain(HttpSecurity http,
                                                  JwtUtil jwtUtil,
                                                  JsonAuthenticationEntryPoint authenticationEntryPoint,
                                                  JsonAccessDeniedHandler accessDeniedHandler) throws Exception {
        return http
                .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .csrf(csrfConfig -> csrfConfig
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler())
                        // The default strategy clears the token whenever a request is authenticated, meant for a
                        // one-time login. JwtTokenValidatorFilter authenticates every request, so the default
                        // would delete the XSRF-TOKEN cookie after each call and fail the next write with 403.
                        .sessionAuthenticationStrategy(new NullAuthenticatedSessionStrategy())
                        // The H2 console posts its own forms and knows nothing about our token.
                        .ignoringRequestMatchers("/h2-console/**"))
                // Uses the corsConfigurationSource bean below.
                .cors(withDefaults())
                // The H2 console renders in frames from the same origin.
                .headers(headers -> headers.frameOptions(frame -> frame.sameOrigin()))
                .authorizeHttpRequests(requests -> {
                    publicPaths.forEach(path -> requests.requestMatchers(path).permitAll());
                    publicGetPaths.forEach(path -> requests.requestMatchers(HttpMethod.GET, path).permitAll());
                    publicPostPaths.forEach(path -> requests.requestMatchers(HttpMethod.POST, path).permitAll());
                    // After the public rules: the first matching rule wins.
                    adminPaths.forEach(path -> requests.requestMatchers(path).hasRole("ADMIN"));
                    adminWritePaths.forEach(path -> {
                        for (HttpMethod method : List.of(HttpMethod.POST, HttpMethod.PUT, HttpMethod.PATCH, HttpMethod.DELETE)) {
                            requests.requestMatchers(method, path).hasRole("ADMIN");
                        }
                    });
                    employerPaths.forEach(path -> requests.requestMatchers(path).hasRole("EMPLOYER"));
                    jobSeekerPaths.forEach(path -> requests.requestMatchers(path).hasRole("JOB_SEEKER"));
                    securedPaths.forEach(path -> requests.requestMatchers(path).authenticated());
                    requests.anyRequest().denyAll();
                })
                .addFilterBefore(new JwtTokenValidatorFilter(jwtUtil), BasicAuthenticationFilter.class)
                .addFilterAfter(new CsrfCookieFilter(), BasicAuthenticationFilter.class)
                .exceptionHandling(eh -> eh
                        .authenticationEntryPoint(authenticationEntryPoint)
                        .accessDeniedHandler(accessDeniedHandler))
                .formLogin(flc -> flc.disable())
                .httpBasic(hbc -> hbc.disable())
                .logout(lc -> lc.disable())
                .build();
    }

    /**
     * CORS for the React UI, matched by path. The default instead asks Spring MVC which controller will
     * handle the request; for an upload over the size limit that lookup fails, the 413 response went out
     * without CORS headers, and the browser reported a network error instead of the message.
     */
    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration(PathsConfig.API + "/**", config);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationProvider authenticationProvider) {
        return new ProviderManager(authenticationProvider);
    }

    /** BCrypt for new hashes; the {id} prefix lets the algorithm be changed later without breaking old ones. */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return PasswordEncoderFactories.createDelegatingPasswordEncoder();
    }

    @Bean
    public CompromisedPasswordChecker compromisedPasswordChecker() {
        return new HaveIBeenPwnedRestApiPasswordChecker();
    }
}
