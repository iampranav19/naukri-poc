package org.pranav.naukri.security;

import java.io.Serializable;
import java.security.Principal;

/**
 * The principal of an authenticated request, whether it came from a username/password login
 * or from a JWT. {@link #getName()} returns the email, so Authentication.getName() does too.
 */
public record AuthUser(Long id, String email, String role) implements Principal, Serializable {

    @Override
    public String getName() {
        return email;
    }
}
