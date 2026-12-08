package org.pranav.naukri.common.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;

import java.time.LocalDateTime;
import java.util.Map;

/**
 * The single error format returned by every endpoint.
 * {@code fieldErrors} is present only for validation failures: input name -> message,
 * so a frontend can show each message next to the matching form field.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record ErrorResponseDto(
        String apiPath,
        int status,
        String error,
        String errorMessage,
        Map<String, String> fieldErrors,
        LocalDateTime errorTime
) {

    public static ErrorResponseDto of(HttpStatusCode status, String errorMessage, String apiPath) {
        return of(status, errorMessage, apiPath, null);
    }

    public static ErrorResponseDto of(HttpStatusCode status, String errorMessage, String apiPath,
                                      Map<String, String> fieldErrors) {
        String reason = (status instanceof HttpStatus s) ? s.getReasonPhrase() : "Error";
        return new ErrorResponseDto(apiPath, status.value(), reason, errorMessage, fieldErrors, LocalDateTime.now());
    }
}
