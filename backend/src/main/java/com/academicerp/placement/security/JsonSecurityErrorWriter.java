package com.academicerp.placement.security;

import com.academicerp.placement.dto.ErrorResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.time.LocalDateTime;

/**
 * Writes security failures (401 / 403) that happen in the filter chain, before a
 * controller is reached, in the same JSON format as GlobalExceptionHandler.
 */
@Component
@RequiredArgsConstructor
public class JsonSecurityErrorWriter {

    private final ObjectMapper objectMapper;

    /** Not logged in -> 401 instead of a redirect to the Google login page. */
    public AuthenticationEntryPoint unauthorized() {
        return (req, res, ex) -> write(req, res, HttpStatus.UNAUTHORIZED, "Login required");
    }

    /** Logged in but not allowed, or missing / invalid CSRF token -> 403. */
    public AccessDeniedHandler forbidden() {
        return (req, res, ex) -> write(req, res, HttpStatus.FORBIDDEN, "Access denied");
    }

    private void write(HttpServletRequest req, HttpServletResponse res, HttpStatus status, String message)
            throws IOException {
        ErrorResponse body = new ErrorResponse(LocalDateTime.now(), status.value(), status.getReasonPhrase(),
                message, req.getRequestURI(), null);
        res.setStatus(status.value());
        res.setContentType(MediaType.APPLICATION_JSON_VALUE);
        objectMapper.writeValue(res.getOutputStream(), body);
    }
}
