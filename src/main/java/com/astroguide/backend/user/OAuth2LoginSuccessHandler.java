
package com.astroguide.backend.user;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.stereotype.Component;

import java.io.IOException;

@Component
public class OAuth2LoginSuccessHandler
                implements AuthenticationSuccessHandler {

        private final UserRepository userRepository;
        private final String frontendUrl;

        public OAuth2LoginSuccessHandler(
                        UserRepository userRepository,
                        @Value("${app.frontend.url}") String frontendUrl) {
                this.userRepository = userRepository;
                this.frontendUrl = frontendUrl;
        }

        @Override
        public void onAuthenticationSuccess(
                        HttpServletRequest request,
                        HttpServletResponse response,
                        Authentication authentication) throws IOException, ServletException {

                OAuth2User oauth2User = (OAuth2User) authentication.getPrincipal();

                String googleSub = oauth2User.getAttribute("sub");
                String email = oauth2User.getAttribute("email");
                String name = oauth2User.getAttribute("name");
                String pictureUrl = oauth2User.getAttribute("picture");

                if (googleSub == null || email == null || name == null) {
                        response.sendError(
                                        HttpServletResponse.SC_UNAUTHORIZED,
                                        "Required Google account information is missing.");
                        return;
                }

                User user = userRepository.findByGoogleSub(googleSub)
                                .orElseGet(() -> new User(
                                                googleSub,
                                                email,
                                                name,
                                                pictureUrl));

                user.setEmail(email);
                user.setName(name);
                user.setPictureUrl(pictureUrl);

                userRepository.save(user);

                response.sendRedirect(frontendUrl + "/dashboard");
        }
}
