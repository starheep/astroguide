
package com.astroguide.backend.birthprofile.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalTime;

public record BirthProfileRequest(

        @NotBlank(message = "Profile name is required")
        @Size(max = 100, message = "Profile name cannot exceed 100 characters")
        String profileName,

        @NotNull(message = "Birth date is required")
        @PastOrPresent(message = "Birth date cannot be in the future")
        LocalDate birthDate,

        LocalTime birthTime,

        @NotNull(message = "Please specify whether birth time is known")
        Boolean birthTimeKnown,

        @NotBlank(message = "Birthplace city is required")
        @Size(max = 150)
        String birthplaceCity,

        @NotBlank(message = "Birthplace country is required")
        @Size(max = 100)
        String birthplaceCountry,

        @DecimalMin("-90.0")
        @DecimalMax("90.0")
        BigDecimal latitude,

        @DecimalMin("-180.0")
        @DecimalMax("180.0")
        BigDecimal longitude,

        @NotBlank(message = "Timezone is required")
        @Size(max = 100)
        String timeZoneId

) {
}
