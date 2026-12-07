
package com.astroguide.backend.ai.service;

import com.astroguide.backend.user.User;
import com.astroguide.backend.user.UserRepository;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

@Service
public class AuthenticatedUserService {

    private final UserRepository userRepository;

    public AuthenticatedUserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public User getCurrentUser(Jwt jwt) {
        Long userId;

        try {
            userId = Long.parseLong(jwt.getSubject());
        } catch (NumberFormatException exception) {
            throw new IllegalStateException("Invalid authenticated user.");
        }

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalStateException("User account not found."));
    }
}