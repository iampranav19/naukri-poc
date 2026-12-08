package org.pranav.naukri.contact.exception;

import org.pranav.naukri.common.exception.ResourceNotFoundException;

public class ContactNotFoundException extends ResourceNotFoundException {

    public ContactNotFoundException(Long id) {
        super("Contact", "id", id);
    }
}
