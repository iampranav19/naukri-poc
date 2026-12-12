package org.pranav.naukri.auth.exception;

import org.pranav.naukri.common.exception.FieldValidationException;

import java.util.Map;

/** Registration input that passed bean validation but cannot be accepted, e.g. the email is already registered. */
public class RegistrationException extends FieldValidationException {

    public RegistrationException(Map<String, String> fieldErrors) {
        super(fieldErrors);
    }
}
