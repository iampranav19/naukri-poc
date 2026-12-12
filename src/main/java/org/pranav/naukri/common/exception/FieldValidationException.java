package org.pranav.naukri.common.exception;

import lombok.Getter;

import java.util.Map;

/**
 * Input that bean validation on a @RequestBody could not check, e.g. a duplicate email or an
 * uploaded file. Mapped to 400 with {@code fieldErrors}, like any other validation failure.
 */
@Getter
public class FieldValidationException extends RuntimeException {

    private final Map<String, String> fieldErrors;

    public FieldValidationException(Map<String, String> fieldErrors) {
        super("Validation failed");
        this.fieldErrors = Map.copyOf(fieldErrors);
    }
}
