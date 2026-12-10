package org.pranav.naukri.security;

import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

/**
 * Hands the CSRF token to a frontend. The same value is also in the XSRF-TOKEN cookie;
 * send it back in the X-XSRF-TOKEN header on every POST, PUT, PATCH and DELETE.
 */
@RestController
public class CsrfTokenController {

    @GetMapping(path = "/csrf-token", version = "1.0")
    public Map<String, String> csrfToken(CsrfToken csrfToken) {
        return Map.of(
                "headerName", csrfToken.getHeaderName(),
                "parameterName", csrfToken.getParameterName(),
                "token", csrfToken.getToken());
    }
}
