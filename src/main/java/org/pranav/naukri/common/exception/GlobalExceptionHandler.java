package org.pranav.naukri.common.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.pranav.naukri.common.dto.ErrorResponseDto;
import org.springframework.context.MessageSourceResolvable;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.InvalidMediaTypeException;
import org.springframework.http.MediaType;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.ServletWebRequest;
import org.springframework.web.context.request.WebRequest;
import org.springframework.validation.method.ParameterValidationResult;
import org.springframework.web.method.annotation.HandlerMethodValidationException;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Turns every exception into an {@link ErrorResponseDto}.
 * Extending ResponseEntityExceptionHandler means Spring MVC's own errors
 * (bad JSON, wrong method, unknown API version, ...) use the same format.
 */
@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponseDto> handleResourceNotFound(ResourceNotFoundException ex,
                                                                   HttpServletRequest request) {
        return build(HttpStatus.NOT_FOUND, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ErrorResponseDto> handleConflict(ConflictException ex, HttpServletRequest request) {
        return build(HttpStatus.CONFLICT, ex.getMessage(), request.getRequestURI());
    }

    /** Thrown from a controller, e.g. a wrong password on /auth/login. Filter-level 401s use JsonAuthenticationEntryPoint. */
    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<ErrorResponseDto> handleAuthentication(AuthenticationException ex,
                                                                 HttpServletRequest request) {
        return build(HttpStatus.UNAUTHORIZED, ex.getMessage(), request.getRequestURI());
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ErrorResponseDto> handleAccessDenied(AccessDeniedException ex,
                                                               HttpServletRequest request) {
        return build(HttpStatus.FORBIDDEN, "You do not have permission to access this resource",
                request.getRequestURI());
    }

    @ExceptionHandler(FieldValidationException.class)
    public ResponseEntity<ErrorResponseDto> handleFieldValidation(FieldValidationException ex,
                                                                  HttpServletRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ErrorResponseDto.of(HttpStatus.BAD_REQUEST, "Validation failed", request.getRequestURI(),
                        ex.getFieldErrors()));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ErrorResponseDto> handleDataIntegrity(DataIntegrityViolationException ex,
                                                                HttpServletRequest request) {
        log.warn("Data integrity violation on {}: {}", request.getRequestURI(), ex.getMostSpecificCause().getMessage());
        return build(HttpStatus.BAD_REQUEST, "Request data is missing required fields or violates a constraint",
                request.getRequestURI());
    }

    @ExceptionHandler(InvalidMediaTypeException.class)
    public ResponseEntity<ErrorResponseDto> handleInvalidMediaType(InvalidMediaTypeException ex,
                                                                   HttpServletRequest request) {
        return build(HttpStatus.BAD_REQUEST, "Invalid media type in request header: " + ex.getMessage(),
                request.getRequestURI());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponseDto> handleAll(Exception ex, HttpServletRequest request) {
        log.error("Unhandled exception on {}", request.getRequestURI(), ex);
        return build(HttpStatus.INTERNAL_SERVER_ERROR, "An unexpected error occurred", request.getRequestURI());
    }

    /** Constraint violations on @RequestParam / @PathVariable, e.g. @NotBlank on a query parameter. */
    @Override
    protected ResponseEntity<Object> handleHandlerMethodValidationException(HandlerMethodValidationException ex,
                                                                            HttpHeaders headers,
                                                                            HttpStatusCode status,
                                                                            WebRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        for (ParameterValidationResult result : ex.getParameterValidationResults()) {
            String name = result.getMethodParameter().getParameterName();
            for (MessageSourceResolvable error : result.getResolvableErrors()) {
                fieldErrors.putIfAbsent(name != null ? name : "parameter", error.getDefaultMessage());
            }
        }
        return validationFailed(fieldErrors, headers, request);
    }

    /** Constraint violations on a @Valid @RequestBody, e.g. @Email on a DTO field. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex,
                                                                  HttpHeaders headers,
                                                                  HttpStatusCode status,
                                                                  WebRequest request) {
        Map<String, String> fieldErrors = new LinkedHashMap<>();
        // First message per field, so the client gets one clear message per input.
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> fieldErrors.putIfAbsent(e.getField(), e.getDefaultMessage()));
        return validationFailed(fieldErrors, headers, request);
    }

    private ResponseEntity<Object> validationFailed(Map<String, String> fieldErrors, HttpHeaders headers,
                                                    WebRequest request) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).headers(headers)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ErrorResponseDto.of(HttpStatus.BAD_REQUEST, "Validation failed", pathOf(request), fieldErrors));
    }

    private static String pathOf(WebRequest request) {
        return (request instanceof ServletWebRequest swr) ? swr.getRequest().getRequestURI() : "";
    }

    /** The upload is over spring.servlet.multipart.max-file-size / max-request-size. */
    @Override
    protected ResponseEntity<Object> handleMaxUploadSizeExceededException(MaxUploadSizeExceededException ex,
                                                                          HttpHeaders headers,
                                                                          HttpStatusCode status,
                                                                          WebRequest request) {
        return ResponseEntity.status(HttpStatus.CONTENT_TOO_LARGE).headers(headers)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ErrorResponseDto.of(HttpStatus.CONTENT_TOO_LARGE,
                        "The upload is too large: a profile picture can be at most 2 MB and a resume at most 5 MB",
                        pathOf(request)));
    }

    /** Spring MVC's built-in exceptions land here; reshape their ProblemDetail body. */
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(Exception ex, Object body, HttpHeaders headers,
                                                             HttpStatusCode statusCode, WebRequest request) {
        String message;
        if (body instanceof ProblemDetail pd && pd.getDetail() != null) {
            message = pd.getDetail();
        } else if (ex instanceof ResponseStatusException rse && rse.getReason() != null) {
            message = rse.getReason();
        } else {
            message = ex.getMessage();
        }
        return ResponseEntity.status(statusCode).headers(headers)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ErrorResponseDto.of(statusCode, message, pathOf(request)));
    }

    private ResponseEntity<ErrorResponseDto> build(HttpStatus status, String message, String path) {
        // Explicit JSON so the body is still written when the client's Accept header is unusable.
        return ResponseEntity.status(status)
                .contentType(MediaType.APPLICATION_JSON)
                .body(ErrorResponseDto.of(status, message, path));
    }
}
