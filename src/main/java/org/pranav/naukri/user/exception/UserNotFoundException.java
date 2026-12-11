package org.pranav.naukri.user.exception;

import org.pranav.naukri.common.exception.ResourceNotFoundException;

public class UserNotFoundException extends ResourceNotFoundException {

    public UserNotFoundException(String fieldName, Object fieldValue) {
        super("User", fieldName, fieldValue);
    }
}
