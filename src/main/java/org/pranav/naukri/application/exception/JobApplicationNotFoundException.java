package org.pranav.naukri.application.exception;

import org.pranav.naukri.common.exception.ResourceNotFoundException;

public class JobApplicationNotFoundException extends ResourceNotFoundException {

    public JobApplicationNotFoundException(Long id) {
        super("Job application", "id", id);
    }
}
