
package com.astroguide.backend.birthprofile.dto;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;

public record BirthProfileResponse(
        Long id,
        String profileName,
        LocalDate birthDate,
        LocalTime birthTime,
        boolean birthTimeKnown,
        String birthplaceCity,
        String birthplaceCountry,
        BigDecimal latitude,
        BigDecimal longitude,
        String timeZoneId,
        Instant createdAt,
        Instant updatedAt
) {
}
