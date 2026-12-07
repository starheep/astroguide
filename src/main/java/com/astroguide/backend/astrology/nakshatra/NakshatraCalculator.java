
package com.astroguide.backend.astrology.nakshatra;

import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class NakshatraCalculator {

    private static final double NAKSHATRA_SPAN = 360.0 / 27.0;
    private static final double PADA_SPAN = NAKSHATRA_SPAN / 4.0;

    private static final List<String> NAKSHATRAS = List.of(
            "Ashwini", "Bharani", "Krittika",
            "Rohini", "Mrigashira", "Ardra",
            "Punarvasu", "Pushya", "Ashlesha",
            "Magha", "Purva Phalguni", "Uttara Phalguni",
            "Hasta", "Chitra", "Swati",
            "Vishakha", "Anuradha", "Jyeshtha",
            "Mula", "Purva Ashadha", "Uttara Ashadha",
            "Shravana", "Dhanishta", "Shatabhisha",
            "Purva Bhadrapada", "Uttara Bhadrapada", "Revati"
    );

    private static final List<String> RULING_PLANETS = List.of(
            "Ketu", "Venus", "Sun",
            "Moon", "Mars", "Rahu",
            "Jupiter", "Saturn", "Mercury"
    );

    public NakshatraDetails calculate(double moonLongitude) {

        if (!Double.isFinite(moonLongitude)) {
            throw new IllegalArgumentException(
                    "Moon longitude must be a valid number"
            );
        }

        double normalizedLongitude =
                ((moonLongitude % 360.0) + 360.0) % 360.0;

        int nakshatraIndex =
                (int) (normalizedLongitude / NAKSHATRA_SPAN);

        double positionWithinNakshatra =
                normalizedLongitude -
                        (nakshatraIndex * NAKSHATRA_SPAN);

        int pada =
                (int) (positionWithinNakshatra / PADA_SPAN) + 1;

        String rulingPlanet =
                RULING_PLANETS.get(nakshatraIndex % 9);

        return new NakshatraDetails(
                NAKSHATRAS.get(nakshatraIndex),
                pada,
                rulingPlanet
        );
    }

    public record NakshatraDetails(
            String nakshatraName,
            int pada,
            String rulingPlanet
    ) {}
}
