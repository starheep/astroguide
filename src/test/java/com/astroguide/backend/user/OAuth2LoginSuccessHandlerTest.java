package com.astroguide.backend.user;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;

import java.util.Optional;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Unit tests for {@link OAuth2LoginSuccessHandler}.
 *
 * Verifies that:
 * <ul>
 *   <li>The redirect URL is built from the injected {@code frontendUrl} property
 *       rather than a hardcoded string.</li>
 *   <li>Development and production URLs both produce correct redirects.</li>
 *   <li>Missing required Google claims trigger a 401 error response instead
 *       of a redirect.</li>
 * </ul>
 */
@ExtendWith(MockitoExtension.class)
class OAuth2LoginSuccessHandlerTest {

    @Mock private UserRepository userRepository;
    @Mock private HttpServletRequest request;
    @Mock private HttpServletResponse response;
    @Mock private Authentication authentication;
    @Mock private OAuth2User oauth2User;

    private User savedUser;

    @BeforeEach
    void setUp() {
        savedUser = new User("sub-123", "alice@example.com", "Alice", null);
        when(authentication.getPrincipal()).thenReturn(oauth2User);
    }

    // -------------------------------------------------------------------------
    // Helpers
    // -------------------------------------------------------------------------

    private void stubValidGoogleClaims() {
        when(oauth2User.getAttribute("sub")).thenReturn("sub-123");
        when(oauth2User.getAttribute("email")).thenReturn("alice@example.com");
        when(oauth2User.getAttribute("name")).thenReturn("Alice");
        when(oauth2User.getAttribute("picture")).thenReturn(null);
        when(userRepository.findByGoogleSub("sub-123"))
                .thenReturn(Optional.of(savedUser));
        when(userRepository.save(any(User.class))).thenReturn(savedUser);
    }

    // -------------------------------------------------------------------------
    // Redirect URL tests
    // -------------------------------------------------------------------------

    @Test
    void onAuthenticationSuccess_redirectsToDashboardAtConfiguredUrl() throws Exception {
        stubValidGoogleClaims();
        OAuth2LoginSuccessHandler handler =
                new OAuth2LoginSuccessHandler(userRepository, "http://localhost:5173");

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(response).sendRedirect("http://localhost:5173/dashboard");
    }

    @Test
    void onAuthenticationSuccess_redirectsToDashboardAtProductionUrl() throws Exception {
        stubValidGoogleClaims();
        OAuth2LoginSuccessHandler handler =
                new OAuth2LoginSuccessHandler(userRepository, "https://app.astroguide.example.com");

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(response).sendRedirect("https://app.astroguide.example.com/dashboard");
        // Confirm the old hardcoded localhost URL is NOT used.
        verify(response, never()).sendRedirect("http://localhost:5173/dashboard");
    }

    // -------------------------------------------------------------------------
    // User upsert behaviour
    // -------------------------------------------------------------------------

    @Test
    void onAuthenticationSuccess_savesUserRecord() throws Exception {
        stubValidGoogleClaims();
        OAuth2LoginSuccessHandler handler =
                new OAuth2LoginSuccessHandler(userRepository, "http://localhost:5173");

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(userRepository).save(any(User.class));
    }

    @Test
    void onAuthenticationSuccess_createsNewUserWhenNotFound() throws Exception {
        when(oauth2User.getAttribute("sub")).thenReturn("new-sub");
        when(oauth2User.getAttribute("email")).thenReturn("newuser@example.com");
        when(oauth2User.getAttribute("name")).thenReturn("New User");
        when(oauth2User.getAttribute("picture")).thenReturn(null);
        when(userRepository.findByGoogleSub("new-sub")).thenReturn(Optional.empty());
        when(userRepository.save(any(User.class))).thenReturn(savedUser);

        OAuth2LoginSuccessHandler handler =
                new OAuth2LoginSuccessHandler(userRepository, "http://localhost:5173");

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(userRepository).save(any(User.class));
        verify(response).sendRedirect("http://localhost:5173/dashboard");
    }

    // -------------------------------------------------------------------------
    // Missing claims — must send 401, not redirect
    // -------------------------------------------------------------------------

    @Test
    void onAuthenticationSuccess_sendError401WhenSubIsMissing() throws Exception {
        when(oauth2User.getAttribute("sub")).thenReturn(null);
        when(oauth2User.getAttribute("email")).thenReturn("alice@example.com");
        when(oauth2User.getAttribute("name")).thenReturn("Alice");

        OAuth2LoginSuccessHandler handler =
                new OAuth2LoginSuccessHandler(userRepository, "http://localhost:5173");

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(response).sendError(eq(HttpServletResponse.SC_UNAUTHORIZED), any(String.class));
        verify(response, never()).sendRedirect(any());
    }

    @Test
    void onAuthenticationSuccess_sendError401WhenEmailIsMissing() throws Exception {
        when(oauth2User.getAttribute("sub")).thenReturn("sub-123");
        when(oauth2User.getAttribute("email")).thenReturn(null);
        when(oauth2User.getAttribute("name")).thenReturn("Alice");

        OAuth2LoginSuccessHandler handler =
                new OAuth2LoginSuccessHandler(userRepository, "http://localhost:5173");

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(response).sendError(eq(HttpServletResponse.SC_UNAUTHORIZED), any(String.class));
        verify(response, never()).sendRedirect(any());
    }

    @Test
    void onAuthenticationSuccess_sendError401WhenNameIsMissing() throws Exception {
        when(oauth2User.getAttribute("sub")).thenReturn("sub-123");
        when(oauth2User.getAttribute("email")).thenReturn("alice@example.com");
        when(oauth2User.getAttribute("name")).thenReturn(null);

        OAuth2LoginSuccessHandler handler =
                new OAuth2LoginSuccessHandler(userRepository, "http://localhost:5173");

        handler.onAuthenticationSuccess(request, response, authentication);

        verify(response).sendError(eq(HttpServletResponse.SC_UNAUTHORIZED), any(String.class));
        verify(response, never()).sendRedirect(any());
    }
}
