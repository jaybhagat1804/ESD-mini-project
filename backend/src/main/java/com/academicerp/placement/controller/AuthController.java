package com.academicerp.placement.controller;

import com.academicerp.placement.dto.CurrentUserResponse;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Login is started by the browser at /oauth2/authorization/google (handled by Spring Security).
 * Logout is POST /api/auth/logout (also handled by Spring Security).
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    /** Current user and role; also issues the XSRF-TOKEN cookie the frontend needs for writes. */
    @GetMapping("/me")
    public ResponseEntity<CurrentUserResponse> me(@AuthenticationPrincipal OidcUser user, CsrfToken csrfToken) {
        csrfToken.getToken(); // forces the deferred CSRF cookie to be written

        String role = user.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(a -> a.startsWith("ROLE_"))
                .map(a -> a.substring("ROLE_".length()))
                .findFirst()
                .orElse(null);

        return ResponseEntity.ok(new CurrentUserResponse(user.getEmail(), user.getFullName(), user.getPicture(), role));
    }
}
