
package com.astroguide.backend.config;

import com.astroguide.backend.user.OAuth2LoginSuccessHandler;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.server.resource.web.BearerTokenResolver;
import org.springframework.security.oauth2.server.resource.web.DefaultBearerTokenResolver;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.csrf.CookieCsrfTokenRepository;
import org.springframework.security.web.csrf.CsrfToken;
import org.springframework.security.web.csrf.CsrfTokenRequestAttributeHandler;
import org.springframework.security.web.csrf.CsrfTokenRequestHandler;
import org.springframework.security.web.csrf.XorCsrfTokenRequestAttributeHandler;
import org.springframework.util.StringUtils;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;
import java.util.function.Supplier;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler;

    /**
     * Allowed CORS origin for the SPA frontend.
     * Defaults to localhost:5173 for local development.
     * Override with the APP_FRONTEND_URL environment variable in production.
     */
    private final String frontendUrl;

    public SecurityConfig(
            OAuth2LoginSuccessHandler oAuth2LoginSuccessHandler,
            @Value("${app.frontend.url}") String frontendUrl) {
        this.oAuth2LoginSuccessHandler = oAuth2LoginSuccessHandler;
        this.frontendUrl = frontendUrl;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http)
            throws Exception {

        DefaultBearerTokenResolver defaultResolver =
                new DefaultBearerTokenResolver();

        /*
         * Custom BearerTokenResolver: skip Bearer token extraction for the
         * /api/auth/token endpoint so an OAuth2-authenticated session can reach
         * it without being intercepted by the resource-server filter.
         */
        BearerTokenResolver bearerTokenResolver =
                (HttpServletRequest request) -> {
                    if ("/api/auth/token".equals(request.getServletPath())) {
                        return null;
                    }
                    return defaultResolver.resolve(request);
                };

        CookieCsrfTokenRepository csrfRepository =
                CookieCsrfTokenRepository.withHttpOnlyFalse();

        http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfRepository)
                        .csrfTokenRequestHandler(new SpaCsrfTokenRequestHandler())
                        /*
                         * /api/auth/token is excluded from CSRF because it is the
                         * session-to-JWT exchange; the OAuth2 session cookie itself
                         * proves identity and the response is a short-lived Bearer
                         * token, not a session-mutating action.
                         */
                        .ignoringRequestMatchers("/api/auth/token")
                )
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/error",
                                "/actuator/health",
                                // /api/auth/token: session-to-JWT exchange — must
                                // be reachable before a Bearer token is available.
                                "/api/auth/token",
                                // /api/csrf: SPA fetches the CSRF cookie here before
                                // any state-changing request; must be unauthenticated.
                                "/api/csrf"
                        ).permitAll()
                        .anyRequest().authenticated()
                )
                .oauth2Login(oauth2 -> oauth2
                        .successHandler(oAuth2LoginSuccessHandler)
                )
                .oauth2ResourceServer(oauth2 -> oauth2
                        .bearerTokenResolver(bearerTokenResolver)
                        .jwt(Customizer.withDefaults())
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        /*
         * Restrict CORS to the known frontend origin only.
         * In production this is the value of APP_FRONTEND_URL.
         */
        configuration.setAllowedOrigins(List.of(frontendUrl));
        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS")
        );
        configuration.setAllowedHeaders(
                List.of("Content-Type", "X-XSRF-TOKEN", "Authorization")
        );
        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    /**
     * Hybrid CSRF token request handler for Single-Page Applications.
     *
     * <p>When the client sends the token via the {@code X-XSRF-TOKEN} header
     * (the SPA pattern), the raw cookie value is compared without the XOR mask
     * applied by {@link XorCsrfTokenRequestAttributeHandler}.  When the token
     * arrives in a form field (the traditional pattern), the XOR-masked value
     * is used.
     *
     * <p>The {@code handle} method eagerly loads the deferred token to ensure
     * the XSRF-TOKEN cookie is set on every response, including the first one,
     * so the SPA can read it immediately.
     */
    private static final class SpaCsrfTokenRequestHandler
            implements CsrfTokenRequestHandler {

        private final CsrfTokenRequestAttributeHandler plainHandler =
                new CsrfTokenRequestAttributeHandler();

        private final XorCsrfTokenRequestAttributeHandler xorHandler =
                new XorCsrfTokenRequestAttributeHandler();

        @Override
        public void handle(
                HttpServletRequest request,
                HttpServletResponse response,
                Supplier<CsrfToken> deferredCsrfToken) {
            xorHandler.handle(request, response, deferredCsrfToken);
            // Eagerly subscribe to the deferred token so the cookie is written.
            deferredCsrfToken.get();
        }

        @Override
        public String resolveCsrfTokenValue(
                HttpServletRequest request,
                CsrfToken csrfToken) {
            String headerValue = request.getHeader(csrfToken.getHeaderName());

            if (StringUtils.hasText(headerValue)) {
                // Header submission from SPA: use the raw (unmasked) value.
                return plainHandler.resolveCsrfTokenValue(request, csrfToken);
            }

            // Form submission: use the XOR-masked value.
            return xorHandler.resolveCsrfTokenValue(request, csrfToken);
        }
    }
}
