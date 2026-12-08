package org.pranav.naukri.company.exception;

import org.pranav.naukri.common.exception.ResourceNotFoundException;

public class CompanyNotFoundException extends ResourceNotFoundException {

    public CompanyNotFoundException(Long id) {
        super("Company", "id", id);
    }
}
