package org.pranav.naukri.job.exception;

import org.pranav.naukri.common.exception.ResourceNotFoundException;

public class JobNotFoundException extends ResourceNotFoundException {

    public JobNotFoundException(Long id) {
        super("Job", "id", id);
    }
}
