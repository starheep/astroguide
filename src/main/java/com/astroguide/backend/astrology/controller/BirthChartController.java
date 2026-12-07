package com.astroguide.backend.astrology.controller;

import com.astroguide.backend.astrology.model.BirthChart;
import com.astroguide.backend.astrology.service.BirthChartService;
import com.astroguide.backend.user.User;
import com.astroguide.backend.user.UserRepository;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/birth-charts")
public class BirthChartController {

    private final BirthChartService birthChartService;
    private final UserRepository userRepository;

    public BirthChartController(
            BirthChartService birthChartService,
            UserRepository userRepository) {
        this.birthChartService = birthChartService;
        this.userRepository = userRepository;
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
    public ResponseEntity<BirthChart> generateChart(
            @PathVariable Long birthProfileId,
            @AuthenticationPrincipal Object principal) {

        Long userId = getAuthenticatedUserId(principal);

        BirthChart chart = birthChartService.generateChart(
                birthProfileId,
                userId
        );

        return ResponseEntity.ok(chart);
    }
}
