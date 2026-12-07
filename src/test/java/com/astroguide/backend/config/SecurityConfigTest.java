package com.astroguide.backend.config;

import com.astroguide.backend.birthprofile.BirthProfileController;
import com.astroguide.backend.birthprofile.BirthProfileService;
import com.astroguide.backend.security.AuthController;
import com.astroguide.backend.security.JwtConfig;
import com.astroguide.backend.security.JwtService;
import com.astroguide.backend.user.OAuth2LoginSuccessHandler;
import com.astroguide.backend.user.UserRepository;
import jakarta.servlet.http.Cookie;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.oauth2Login;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Web-layer security slice tests for {@link SecurityConfig}.
 *
 * Uses {@code @WebMvcTest} so no real database or OAuth2 round-trip is needed.
 * All repository / service dependencies are mocked by Mockito.
 *
 * Profile "test" activates {@code application-test.properties} which provides
 * stub credentials so that Spring's property binding does not fail.
 */
@WebMvcTest(controllers = {
        CsrfController.class,
        AuthController.class,
        BirthProfileController.class
})
@Import({SecurityConfig.class, JwtConfig.class, OAuth2LoginSuccessHandler.class})
@ActiveProfiles("test")
class SecurityConfigTest {

    @Autowired
    private MockMvc mockMvc;

    // Mocked beans required by the controllers under test.
    @MockitoBean
    private JwtService jwtService;

    @MockitoBean
    private UserRepository userRepository;

    @MockitoBean
    private BirthProfileService birthProfileService;

    private Cookie createCsrfCookie(String token) {
        return new Cookie("XSRF-TOKEN", token);
    }

    // -------------------------------------------------------------------------
    // Public endpoints — must be reachable without authentication
    // -------------------------------------------------------------------------

    @Test
    void getCsrfToken_isPubliclyAccessible() throws Exception {
        mockMvc.perform(get("/api/csrf"))
                .andExpect(status().isOk());
    }

    @Test
    void getCsrfToken_responseContainsCsrfFields() throws Exception {
        mockMvc.perform(get("/api/csrf"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").exists())
                .andExpect(jsonPath("$.headerName").value("X-XSRF-TOKEN"))
                .andExpect(jsonPath("$.parameterName").value("_csrf"));
    }

    @Test
    void getCsrfToken_setsCsrfCookie() throws Exception {
        mockMvc.perform(get("/api/csrf"))
                .andExpect(status().isOk())
                .andExpect(cookie().exists("XSRF-TOKEN"));
    }

    @Test
    void actuatorHealth_isPubliclyAccessible() throws Exception {
        // In this @WebMvcTest slice with specific controllers, Actuator health controllers are not loaded.
        // The request passes security filters (permitAll) and reaches DispatcherServlet (404),
        // confirming security does NOT reject it with 401 Unauthorized or redirect to login.
        mockMvc.perform(get("/actuator/health"))
                .andExpect(status().isNotFound());
    }

    // -------------------------------------------------------------------------
    // Protected endpoints — must reject unauthenticated requests
    // -------------------------------------------------------------------------

    @Test
    void getBirthProfiles_withoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/birth-profiles"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getBirthProfile_withoutAuth_returns401() throws Exception {
        mockMvc.perform(get("/api/birth-profiles/1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void createBirthProfile_withoutAuth_withoutCsrf_returns403() throws Exception {
        // Without CSRF token, CSRF filter rejects before reaching authorization
        mockMvc.perform(post("/api/birth-profiles")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void createBirthProfile_withoutAuth_withCsrf_returns401() throws Exception {
        // When CSRF token is provided, the request passes CSRF and is rejected by authorization
        mockMvc.perform(post("/api/birth-profiles")
                        .cookie(createCsrfCookie("csrf123"))
                        .header("X-XSRF-TOKEN", "csrf123")
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deleteBirthProfile_withoutAuth_withCsrf_returns401() throws Exception {
        mockMvc.perform(delete("/api/birth-profiles/1")
                        .cookie(createCsrfCookie("csrf123"))
                        .header("X-XSRF-TOKEN", "csrf123"))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // Protected endpoints — must accept a valid JWT Bearer token
    // -------------------------------------------------------------------------

    @Test
    void getBirthProfiles_withValidJwt_returns200() throws Exception {
        mockMvc.perform(get("/api/birth-profiles")
                        .with(jwt().jwt(j -> j
                                .subject("1")
                                .issuer("astroguide")
                                .claim("email", "alice@example.com")
                                .claim("name", "Alice"))))
                .andExpect(status().isOk());
    }

    @Test
    void getBirthProfileById_withValidJwt_returns404ForMissingProfile() throws Exception {
        org.mockito.Mockito.when(birthProfileService.getProfileById(org.mockito.ArgumentMatchers.anyLong(),
                        org.mockito.ArgumentMatchers.anyLong()))
                .thenThrow(new com.astroguide.backend.birthprofile.exception.BirthProfileNotFoundException(99L));

        mockMvc.perform(get("/api/birth-profiles/99")
                        .with(jwt().jwt(j -> j.subject("1").issuer("astroguide"))))
                .andExpect(status().isNotFound());
    }

    // -------------------------------------------------------------------------
    // CSRF protection — session-based state-changing requests require CSRF token
    // -------------------------------------------------------------------------

    @Test
    void createBirthProfile_withOAuth2Session_withoutCsrfToken_returns403() throws Exception {
        // A browser session from OAuth2 login attempting a state-changing POST without CSRF token must be rejected
        mockMvc.perform(post("/api/birth-profiles")
                        .with(oauth2Login())
                        .contentType("application/json")
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void createBirthProfile_withOAuth2Session_withCsrfToken_passesCsrf() throws Exception {
        // Providing valid CSRF cookie and X-XSRF-TOKEN header allows session request to pass CSRF
        mockMvc.perform(post("/api/birth-profiles")
                        .with(oauth2Login())
                        .cookie(createCsrfCookie("csrf123"))
                        .header("X-XSRF-TOKEN", "csrf123")
                        .contentType("application/json")
                        .content("{}"))
                // Passes CSRF and reaches controller where empty body fails @Valid -> 400 Bad Request
                .andExpect(status().isBadRequest());
    }

    @Test
    void deleteBirthProfile_withOAuth2Session_withoutCsrfToken_returns403() throws Exception {
        mockMvc.perform(delete("/api/birth-profiles/1")
                        .with(oauth2Login()))
                .andExpect(status().isForbidden());
    }

    // -------------------------------------------------------------------------
    // /api/auth/token CSRF exclusion — POST must NOT require CSRF token
    // -------------------------------------------------------------------------

    @Test
    void issueToken_withOauth2Session_isExemptFromCsrf() throws Exception {
        mockMvc.perform(post("/api/auth/token"))
                .andExpect(status().isUnauthorized());
    }

    // -------------------------------------------------------------------------
    // CORS configuration tests
    // -------------------------------------------------------------------------

    @Test
    void corsPreflight_allowedOrigin_returnsCorsHeaders() throws Exception {
        mockMvc.perform(options("/api/birth-profiles")
                        .header("Origin", "http://localhost:5173")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(status().isOk())
                .andExpect(header().string("Access-Control-Allow-Origin", "http://localhost:5173"))
                .andExpect(header().string("Access-Control-Allow-Credentials", "true"));
    }

    @Test
    void corsPreflight_untrustedOrigin_rejectsCorsHeaders() throws Exception {
        mockMvc.perform(options("/api/birth-profiles")
                        .header("Origin", "http://untrusted-attacker.com")
                        .header("Access-Control-Request-Method", "GET"))
                .andExpect(header().doesNotExist("Access-Control-Allow-Origin"));
    }
}
