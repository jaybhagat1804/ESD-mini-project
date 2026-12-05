package com.academicerp.placement.config;

import com.academicerp.placement.security.ErpOidcUserService;
import com.academicerp.placement.security.JsonSecurityErrorWriter;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.logout.HttpStatusReturningLogoutSuccessHandler;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.web.util.UriComponentsBuilder;

/**
 * Google OAuth login + role based access.
 * - /api/** requires login; offer writes require ROLE_ADMIN (URL rules below + @PreAuthorize on the controller).
 * - Session cookie after login; CSRF token in the XSRF-TOKEN cookie, sent back in the X-XSRF-TOKEN header.
 */
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final ErpOidcUserService oidcUserService;
    private final JsonSecurityErrorWriter errorWriter;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf
                        .csrfTokenRepository(CookieCsrfTokenRepository.withHttpOnlyFalse())
                        .csrfTokenRequestHandler(new CsrfTokenRequestAttributeHandler()))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/oauth2/**", "/login/**", "/error").permitAll()
                        // URL-level guard runs before body validation, so a USER always gets 403
                        .requestMatchers(HttpMethod.POST, "/api/offers/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/offers/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/offers/**").hasRole("ADMIN")
                        .anyRequest().authenticated())
                .oauth2Login(oauth -> oauth
                        .userInfoEndpoint(userInfo -> userInfo.oidcUserService(oidcUserService))
                        .successHandler((req, res, auth) -> res.sendRedirect(frontendUrl))
                        .failureHandler((req, res, ex) -> res.sendRedirect(
                                UriComponentsBuilder.fromUriString(frontendUrl)
                                        .path("/login")
                                        .queryParam("error", ex.getMessage())
                                        .encode().build().toUriString())))
                .logout(logout -> logout
                        .logoutUrl("/api/auth/logout")
                        .logoutSuccessHandler(new HttpStatusReturningLogoutSuccessHandler(HttpStatus.NO_CONTENT)))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(errorWriter.unauthorized())
                        .accessDeniedHandler(errorWriter.forbidden()));

        return http.build();
    }
}
