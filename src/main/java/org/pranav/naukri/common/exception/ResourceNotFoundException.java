package org.pranav.naukri.common.exception;

/** Base class for "this thing does not exist" errors. Always mapped to 404. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String resourceName, String fieldName, Object fieldValue) {
        super(String.format("%s not found with %s '%s'", resourceName, fieldName, fieldValue));
    }
}
