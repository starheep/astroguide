package com.astroguide.backend.astrology.interpretation;

import com.astroguide.backend.user.User;
import com.astroguide.backend.user.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/interpretations")
public class InterpretationController {

    private final InterpretationService interpretationService;
    private final UserRepository userRepository;
    private final LifePredictionService lifePredictionService;

    public InterpretationController(
            InterpretationService interpretationService,
            UserRepository userRepository, LifePredictionService lifePredictionService) {

        this.interpretationService = interpretationService;
        this.userRepository = userRepository;
        this.lifePredictionService = lifePredictionService;
    }

    private Long getAuthenticatedUserId(Object principal) {

        if (principal instanceof OAuth2User oauth2User) {

            String googleSub = oauth2User.getAttribute("sub");

            if (googleSub == null) {
                throw new IllegalStateException(
                        "Google account identifier is missing");
            }

            User user = userRepository.findByGoogleSub(googleSub)
                    .orElseThrow(() -> new IllegalStateException(
                            "Authenticated user record was not found"));

            return user.getId();
        }

        if (principal instanceof Jwt jwt) {
            return Long.valueOf(jwt.getSubject());
        }

        throw new IllegalStateException(
                "Unsupported authentication principal");
    }

    @GetMapping("/{birthProfileId}")
    public ResponseEntity<InterpretationResult> generateInterpretation(
            @PathVariable Long birthProfileId,
            @AuthenticationPrincipal Object principal) {

        Long userId = getAuthenticatedUserId(principal);

        InterpretationResult result =
                interpretationService.generateInterpretation(
                        birthProfileId,
                        userId
                );

        return ResponseEntity.ok(result);
    }
    @GetMapping("/life-prediction/{birthProfileId}")
    public ResponseEntity<LifePrediction> generateLifePrediction(
            @PathVariable Long birthProfileId,
            @AuthenticationPrincipal Object principal) {

        Long userId = getAuthenticatedUserId(principal);

        LifePrediction prediction =
                lifePredictionService.generateLifePrediction(
                        birthProfileId,
                        userId
                );

        return ResponseEntity.ok(prediction);
    }
}
