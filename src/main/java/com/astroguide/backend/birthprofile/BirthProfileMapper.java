
package com.astroguide.backend.birthprofile;

import com.astroguide.backend.birthprofile.dto.BirthProfileResponse;
import com.astroguide.backend.birthprofile.dto.BirthProfileRequest;
import org.springframework.stereotype.Component;

@Component
public class BirthProfileMapper {

    public BirthProfile toEntity(BirthProfileRequest request) {
        BirthProfile profile = new BirthProfile();

        profile.setProfileName(request.profileName());
        profile.setBirthDate(request.birthDate());
        profile.setBirthTime(request.birthTime());
        profile.setBirthTimeKnown(request.birthTimeKnown());
        profile.setBirthplaceCity(request.birthplaceCity());
        profile.setBirthplaceCountry(request.birthplaceCountry());
        profile.setLatitude(request.latitude());
        profile.setLongitude(request.longitude());
        profile.setTimeZoneId(request.timeZoneId());

        return profile;
    }

    public BirthProfileResponse toResponse(BirthProfile profile) {
        return new BirthProfileResponse(
                profile.getId(),
                profile.getProfileName(),
                profile.getBirthDate(),
                profile.getBirthTime(),
                profile.isBirthTimeKnown(),
                profile.getBirthplaceCity(),
                profile.getBirthplaceCountry(),
                profile.getLatitude(),
                profile.getLongitude(),
                profile.getTimeZoneId(),
                profile.getCreatedAt(),
                profile.getUpdatedAt()
        );
    }
}
