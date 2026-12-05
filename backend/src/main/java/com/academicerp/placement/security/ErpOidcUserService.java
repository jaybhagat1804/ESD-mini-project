package com.academicerp.placement.security;

import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserRequest;
import org.springframework.security.oauth2.client.oidc.userinfo.OidcUserService;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2Error;
import org.springframework.security.oauth2.core.oidc.user.DefaultOidcUser;
import org.springframework.security.oauth2.core.oidc.user.OidcUser;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Called by Spring Security after Google login succeeds. Replaces Google's default
 * authorities with the application role looked up from the employees table.
 */
@Service
@RequiredArgsConstructor
public class ErpOidcUserService extends OidcUserService {

    private final RoleService roleService;

    @Override
    public OidcUser loadUser(OidcUserRequest userRequest) throws OAuth2AuthenticationException {
        OidcUser googleUser = super.loadUser(userRequest);
        String email = googleUser.getEmail();

        if (!Boolean.TRUE.equals(googleUser.getEmailVerified())) {
            throw reject("Google email is not verified");
        }

        Role role = roleService.resolveRole(email)
                .orElseThrow(() -> reject("Account " + email + " is not registered as an employee"));

        return new DefaultOidcUser(
                List.of(new SimpleGrantedAuthority(role.authority())),
                googleUser.getIdToken(),
                googleUser.getUserInfo(),
                "email");
    }

    private static OAuth2AuthenticationException reject(String message) {
        return new OAuth2AuthenticationException(new OAuth2Error("access_denied", message, null), message);
    }
}
