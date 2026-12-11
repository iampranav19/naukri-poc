package org.pranav.naukri.common.exception;

/** The request is valid but clashes with the current state, e.g. a duplicate name. Always mapped to 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
