package com.astroguide.backend.security;

import com.astroguide.backend.user.User;
import com.astroguide.backend.user.UserRepository;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final JwtService jwtService;
    private final UserRepository userRepository;

    public AuthController(
            JwtService jwtService,
            UserRepository userRepository) {
        this.jwtService = jwtService;
        this.userRepository = userRepository;
    }

    @PostMapping("/token")
    public ResponseEntity<?> issueToken(
            @AuthenticationPrincipal Object principal) {

        if (!(principal instanceof OAuth2User oauth2User)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error",
                            "Please sign in with Google first."));
        }

        String googleSub = oauth2User.getAttribute("sub");

        if (googleSub == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error",
                            "Google account identifier is missing."));
        }

        User user = userRepository.findByGoogleSub(googleSub)
                .orElse(null);

        if (user == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error",
                            "Authenticated user record was not found."));
        }

        String token = jwtService.generateToken(user);

        Map<String, Object> response = Map.of(
                "access_token", token,
                "token_type", "Bearer",
                "expires_in", 900
        );

        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .header("Pragma", "no-cache")
                .body(response);
    }
}