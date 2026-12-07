
package com.astroguide.backend.birthprofile;

import com.astroguide.backend.birthprofile.dto.BirthProfileRequest;
import com.astroguide.backend.birthprofile.dto.BirthProfileResponse;
import com.astroguide.backend.birthprofile.exception.BirthProfileNotFoundException;
import com.astroguide.backend.user.User;
import com.astroguide.backend.user.UserRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class BirthProfileService {

    private final BirthProfileRepository birthProfileRepository;
    private final BirthProfileMapper birthProfileMapper;
    private final UserRepository userRepository;
    private final GeocodingService geocodingService;

    public BirthProfileService(
            BirthProfileRepository birthProfileRepository,
            BirthProfileMapper birthProfileMapper,
            UserRepository userRepository,
            GeocodingService geocodingService) {

        this.birthProfileRepository = birthProfileRepository;
        this.birthProfileMapper = birthProfileMapper;
        this.userRepository = userRepository;
        this.geocodingService = geocodingService;
    }

    public List<BirthProfileResponse> getAllProfiles(Long userId) {
        return birthProfileRepository.findAllByUser_Id(userId)
                .stream()
                .map(birthProfileMapper::toResponse)
                .toList();
    }

    public BirthProfileResponse getProfileById(Long id, Long userId) {
        BirthProfile profile = birthProfileRepository
                .findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new BirthProfileNotFoundException(id));

        return birthProfileMapper.toResponse(profile);
    }

    @Transactional
    public BirthProfileResponse createProfile(
            BirthProfileRequest request,
            Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalStateException(
                        "Authenticated user record was not found"));

        BirthProfile profile = birthProfileMapper.toEntity(request);
        profile.setUser(user);

        updateCoordinates(profile);

        BirthProfile savedProfile = birthProfileRepository.save(profile);

        return birthProfileMapper.toResponse(savedProfile);
    }

    @Transactional
    public BirthProfileResponse updateProfile(
            Long id,
            BirthProfileRequest request,
            Long userId) {

        BirthProfile existingProfile = birthProfileRepository
                .findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new BirthProfileNotFoundException(id));

        BirthProfile updatedData = birthProfileMapper.toEntity(request);

        existingProfile.setProfileName(updatedData.getProfileName());
        existingProfile.setBirthDate(updatedData.getBirthDate());
        existingProfile.setBirthTime(updatedData.getBirthTime());
        existingProfile.setBirthTimeKnown(updatedData.isBirthTimeKnown());
        existingProfile.setBirthplaceCity(updatedData.getBirthplaceCity());
        existingProfile.setBirthplaceCountry(updatedData.getBirthplaceCountry());
        existingProfile.setLatitude(updatedData.getLatitude());
        existingProfile.setLongitude(updatedData.getLongitude());
        existingProfile.setTimeZoneId(updatedData.getTimeZoneId());

        updateCoordinates(existingProfile);

        BirthProfile savedProfile =
                birthProfileRepository.save(existingProfile);

        return birthProfileMapper.toResponse(savedProfile);
    }

    private void updateCoordinates(BirthProfile profile) {

        boolean latitudeMissing = profile.getLatitude() == null;
        boolean longitudeMissing = profile.getLongitude() == null;

        if (latitudeMissing != longitudeMissing) {
            throw new IllegalArgumentException(
                    "Please provide both latitude and longitude, or leave both empty."
            );
        }

        if (latitudeMissing) {
            GeocodingService.Coordinates coordinates =
                    geocodingService.findCoordinates(
                            profile.getBirthplaceCity(),
                            profile.getBirthplaceCountry()
                    );

            profile.setLatitude(coordinates.latitude());
            profile.setLongitude(coordinates.longitude());
        }
    }

    @Transactional
    public void deleteProfile(Long id, Long userId) {

        BirthProfile profile = birthProfileRepository
                .findByIdAndUser_Id(id, userId)
                .orElseThrow(() -> new BirthProfileNotFoundException(id));

        birthProfileRepository.delete(profile);
    }
}
