package com.academicerp.placement.security;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oidcLogin;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** Verifies RBAC rules: anonymous -> 401, USER -> read only, ADMIN -> full access. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class SecurityAccessTest {

    private static final String VALID_OFFER = """
            {"organisationId": 2, "profile": "Security Test Role", "intake": 3, "domainIds": [1]}
            """;

    @Autowired
    private MockMvc mvc;

    private static RequestPostProcessor admin() {
        return oidcLogin()
                .idToken(t -> t.claim("email", "admin@test.com"))
                .authorities(new SimpleGrantedAuthority(Role.ADMIN.authority()));
    }

    private static RequestPostProcessor user() {
        return oidcLogin()
                .idToken(t -> t.claim("email", "user@test.com"))
                .authorities(new SimpleGrantedAuthority(Role.USER.authority()));
    }

    @Test
    void anonymous_getOffers_returns401Json() throws Exception {
        mvc.perform(get("/api/offers"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.message").value("Login required"));
    }

    @Test
    void user_canReadOffersAndLookups() throws Exception {
        mvc.perform(get("/api/offers").with(user())).andExpect(status().isOk());
        mvc.perform(get("/api/domains").with(user())).andExpect(status().isOk());
    }

    @Test
    void user_cannotCreateUpdateOrDelete() throws Exception {
        mvc.perform(post("/api/offers").with(user()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_OFFER))
                .andExpect(status().isForbidden());
        mvc.perform(put("/api/offers/1").with(user()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_OFFER))
                .andExpect(status().isForbidden());
        mvc.perform(delete("/api/offers/1").with(user()).with(csrf()))
                .andExpect(status().isForbidden());
    }

    @Test
    void user_withInvalidBody_stillGets403Not400() throws Exception {
        mvc.perform(post("/api/offers").with(user()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_canCreateOffer() throws Exception {
        mvc.perform(post("/api/offers").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_OFFER))
                .andExpect(status().isCreated())
                .andExpect(header().exists("Location"))
                .andExpect(jsonPath("$.profile").value("Security Test Role"));
    }

    @Test
    void admin_withoutCsrfToken_returns403() throws Exception {
        mvc.perform(post("/api/offers").with(admin())
                        .contentType(MediaType.APPLICATION_JSON).content(VALID_OFFER))
                .andExpect(status().isForbidden());
    }

    @Test
    void admin_invalidBody_returns400WithFieldErrors() throws Exception {
        mvc.perform(post("/api/offers").with(admin()).with(csrf())
                        .contentType(MediaType.APPLICATION_JSON).content("{\"intake\": 0}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fieldErrors.intake").exists())
                .andExpect(jsonPath("$.fieldErrors.profile").exists());
    }

    @Test
    void me_returnsCurrentUserAndRole() throws Exception {
        mvc.perform(get("/api/auth/me").with(admin()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.email").value("admin@test.com"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void logout_returns204() throws Exception {
        mvc.perform(post("/api/auth/logout").with(user()).with(csrf()))
                .andExpect(status().isNoContent());
    }
}
