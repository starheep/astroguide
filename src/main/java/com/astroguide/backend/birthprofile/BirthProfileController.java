
package com.astroguide.backend.birthprofile;

import com.astroguide.backend.birthprofile.dto.BirthProfileRequest;
import com.astroguide.backend.birthprofile.dto.BirthProfileResponse;
import com.astroguide.backend.user.User;
import com.astroguide.backend.user.UserRepository;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/birth-profiles")
public class BirthProfileController {

    private final BirthProfileService birthProfileService;
    private final UserRepository userRepository;

    public BirthProfileController(
            BirthProfileService birthProfileService,
            UserRepository userRepository) {
        this.birthProfileService = birthProfileService;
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

    @PostMapping
    public ResponseEntity<BirthProfileResponse> createProfile(
            @Valid @RequestBody BirthProfileRequest request,
            @AuthenticationPrincipal Object principal) {

        Long userId = getAuthenticatedUserId(principal);

        BirthProfileResponse response =
                birthProfileService.createProfile(request, userId);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<BirthProfileResponse>> getAllProfiles(
            @AuthenticationPrincipal Object principal) {

        Long userId = getAuthenticatedUserId(principal);

        return ResponseEntity.ok(
                birthProfileService.getAllProfiles(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<BirthProfileResponse> getProfileById(
            @PathVariable Long id,
            @AuthenticationPrincipal Object principal) {

        Long userId = getAuthenticatedUserId(principal);

        return ResponseEntity.ok(
                birthProfileService.getProfileById(id, userId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<BirthProfileResponse> updateProfile(
            @PathVariable Long id,
            @Valid @RequestBody BirthProfileRequest request,
            @AuthenticationPrincipal Object principal) {

        Long userId = getAuthenticatedUserId(principal);

        BirthProfileResponse response =
                birthProfileService.updateProfile(id, request, userId);

        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProfile(
            @PathVariable Long id,
            @AuthenticationPrincipal Object principal) {

        Long userId = getAuthenticatedUserId(principal);

        birthProfileService.deleteProfile(id, userId);

        return ResponseEntity.noContent().build();
    }
}
