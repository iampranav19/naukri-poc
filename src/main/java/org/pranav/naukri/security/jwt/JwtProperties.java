package org.pranav.naukri.security.jwt;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

import java.time.Duration;

/**
 * naukri.jwt.* from application.properties.
 *
 * @param secret     Base64 HMAC key, at least 32 bytes once decoded
 * @param expiration how long a token stays valid, e.g. 8h
 * @param issuer     written to and checked against the token's "iss" claim
 */
@Validated
@ConfigurationProperties(prefix = "naukri.jwt")
public record JwtProperties(@NotBlank String secret, @NotNull Duration expiration, @NotBlank String issuer) {
}
