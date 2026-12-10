package org.pranav.naukri.auth.exception;

import lombok.Getter;

import java.util.Map;

/**
 * Registration input that passed bean validation but cannot be accepted, e.g. the email is
 * already registered. Mapped to 400 with {@code fieldErrors}, like any other validation failure.
 */
@Getter
public class RegistrationException extends RuntimeException {

    private final Map<String, String> fieldErrors;

    public RegistrationException(Map<String, String> fieldErrors) {
        super("Registration failed");
        this.fieldErrors = Map.copyOf(fieldErrors);
    }
}
