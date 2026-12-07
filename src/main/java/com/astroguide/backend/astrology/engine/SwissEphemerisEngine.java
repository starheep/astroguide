
package com.astroguide.backend.astrology.engine;

import com.astroguide.backend.astrology.model.BirthChart;
import com.astroguide.backend.astrology.model.PlanetPosition;
import com.astroguide.backend.astrology.nakshatra.NakshatraCalculator;
import com.astroguide.backend.birthprofile.BirthProfile;
import org.springframework.stereotype.Component;
import swisseph.SweConst;
import swisseph.SweDate;
import swisseph.SwissEph;

import java.math.BigDecimal;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.time.ZonedDateTime;
import java.util.ArrayList;
import java.util.List;

@Component
public class SwissEphemerisEngine implements AstrologyEngine {

    private static final String[] ZODIAC_SIGNS = {
            "Aries", "Taurus", "Gemini", "Cancer",
            "Leo", "Virgo", "Libra", "Scorpio",
            "Sagittarius", "Capricorn", "Aquarius", "Pisces"
    };

    private static final int[] PLANETS = {
            SweConst.SE_SUN,
            SweConst.SE_MOON,
            SweConst.SE_MARS,
            SweConst.SE_MERCURY,
            SweConst.SE_JUPITER,
            SweConst.SE_VENUS,
            SweConst.SE_SATURN
    };

    private static final String[] PLANET_NAMES = {
            "Sun", "Moon", "Mars", "Mercury",
            "Jupiter", "Venus", "Saturn"
    };

    private static final int CALCULATION_FLAGS =
            SweConst.SEFLG_SWIEPH
                    | SweConst.SEFLG_SIDEREAL
                    | SweConst.SEFLG_SPEED;

    private final NakshatraCalculator nakshatraCalculator;

    public SwissEphemerisEngine(
            NakshatraCalculator nakshatraCalculator) {
        this.nakshatraCalculator = nakshatraCalculator;
    }

    @Override
    public BirthChart calculateBirthChart(BirthProfile profile) {

        validateProfile(profile);

        ZoneId birthZone;

        try {
            birthZone = ZoneId.of(profile.getTimeZoneId());
        } catch (DateTimeException exception) {
            throw new IllegalArgumentException(
                    "Invalid birth timezone: " + profile.getTimeZoneId(),
                    exception
            );
        }

        ZonedDateTime utcDateTime = toUtc(
                profile.getBirthDate(),
                profile.getBirthTime(),
                birthZone
        );

        double julianDay = toJulianDay(utcDateTime);

        SwissEph swissEph = new SwissEph();

        try {
            swissEph.swe_set_sid_mode(
                    SweConst.SE_SIDM_LAHIRI,
                    0,
                    0
            );

            Double ascendantLongitude = calculateAscendant(
                    swissEph,
                    julianDay,
                    profile.getLatitude(),
                    profile.getLongitude()
            );

            String ascendantSign = ascendantLongitude == null
                    ? null
                    : getZodiacSign(ascendantLongitude);

            int ascendantSignIndex = ascendantLongitude == null
                    ? -1
                    : getSignIndex(ascendantLongitude);

            List<PlanetPosition> positions = new ArrayList<>();

            double moonLongitude = Double.NaN;

            for (int i = 0; i < PLANETS.length; i++) {

                double longitude = calculateLongitude(
                        swissEph,
                        julianDay,
                        PLANETS[i],
                        PLANET_NAMES[i]
                );

                positions.add(createPosition(
                        PLANET_NAMES[i],
                        longitude,
                        ascendantSignIndex
                ));

                if ("Moon".equals(PLANET_NAMES[i])) {
                    moonLongitude = longitude;
                }
            }

            if (!Double.isFinite(moonLongitude)) {
                throw new IllegalStateException(
                        "Moon longitude could not be calculated."
                );
            }

            NakshatraCalculator.NakshatraDetails nakshatraDetails =
                    nakshatraCalculator.calculate(moonLongitude);

            double rahuLongitude = calculateLongitude(
                    swissEph,
                    julianDay,
                    SweConst.SE_TRUE_NODE,
                    "Rahu"
            );

            positions.add(createPosition(
                    "Rahu",
                    rahuLongitude,
                    ascendantSignIndex
            ));

            double ketuLongitude = normalizeLongitude(
                    rahuLongitude + 180.0
            );

            positions.add(createPosition(
                    "Ketu",
                    ketuLongitude,
                    ascendantSignIndex
            ));

            return new BirthChart(
                    profile.getId(),
                    ascendantSign,
                    positions,
                    nakshatraDetails.nakshatraName(),
                    nakshatraDetails.pada(),
                    nakshatraDetails.rulingPlanet()
            );

        } finally {
            swissEph.swe_close();
        }
    }

    private void validateProfile(BirthProfile profile) {

        if (profile == null) {
            throw new IllegalArgumentException(
                    "Birth profile is required."
            );
        }

        if (profile.getBirthDate() == null) {
            throw new IllegalArgumentException(
                    "Birth date is required."
            );
        }

        if (!profile.isBirthTimeKnown()
                || profile.getBirthTime() == null) {
            throw new IllegalArgumentException(
                    "A known birth time is required for this calculation."
            );
        }

        if (profile.getTimeZoneId() == null
                || profile.getTimeZoneId().isBlank()) {
            throw new IllegalArgumentException(
                    "Birth timezone is required."
            );
        }

        validateCoordinatePair(
                profile.getLatitude(),
                profile.getLongitude()
        );
    }

    private void validateCoordinatePair(
            BigDecimal latitude,
            BigDecimal longitude) {

        if ((latitude == null) != (longitude == null)) {
            throw new IllegalArgumentException(
                    "Both latitude and longitude must be provided together."
            );
        }

        if (latitude == null) {
            return;
        }

        if (latitude.compareTo(BigDecimal.valueOf(-90)) < 0
                || latitude.compareTo(BigDecimal.valueOf(90)) > 0) {
            throw new IllegalArgumentException(
                    "Latitude must be between -90 and 90."
            );
        }

        if (longitude.compareTo(BigDecimal.valueOf(-180)) < 0
                || longitude.compareTo(BigDecimal.valueOf(180)) > 0) {
            throw new IllegalArgumentException(
                    "Longitude must be between -180 and 180."
            );
        }
    }

    static ZonedDateTime toUtc(
            LocalDate birthDate,
            LocalTime birthTime,
            ZoneId birthZone) {

        return ZonedDateTime.of(
                birthDate,
                birthTime,
                birthZone
        ).withZoneSameInstant(ZoneOffset.UTC);
    }

    private double toJulianDay(ZonedDateTime utcDateTime) {

        double decimalHour =
                utcDateTime.getHour()
                        + utcDateTime.getMinute() / 60.0
                        + utcDateTime.getSecond() / 3600.0
                        + utcDateTime.getNano() / 3_600_000_000_000.0;

        SweDate sweDate = new SweDate(
                utcDateTime.getYear(),
                utcDateTime.getMonthValue(),
                utcDateTime.getDayOfMonth(),
                decimalHour
        );

        return sweDate.getJulDay();
    }

    private double calculateLongitude(
            SwissEph swissEph,
            double julianDay,
            int planetId,
            String planetName) {

        double[] coordinates = new double[6];
        StringBuffer error = new StringBuffer();

        int result = swissEph.swe_calc_ut(
                julianDay,
                planetId,
                CALCULATION_FLAGS,
                coordinates,
                error
        );

        if (result < 0) {
            throw new IllegalStateException(
                    planetName + " calculation failed: " + error
            );
        }

        return normalizeLongitude(coordinates[0]);
    }

    private Double calculateAscendant(
            SwissEph swissEph,
            double julianDay,
            BigDecimal latitude,
            BigDecimal longitude) {

        if (latitude == null || longitude == null) {
            return null;
        }

        double[] cusps = new double[13];
        double[] ascmc = new double[10];

        int result = swissEph.swe_houses(
                julianDay,
                SweConst.SEFLG_SIDEREAL,
                latitude.doubleValue(),
                longitude.doubleValue(),
                (int) 'E',
                cusps,
                ascmc
        );

        if (result < 0) {
            throw new IllegalStateException(
                    "Ascendant calculation failed. "
                            + "Please verify the birth coordinates."
            );
        }

        return normalizeLongitude(ascmc[0]);
    }

    private PlanetPosition createPosition(
            String planetName,
            double longitude,
            int ascendantSignIndex) {

        int planetSignIndex = getSignIndex(longitude);

        int houseNumber = ascendantSignIndex < 0
                ? 0
                : ((planetSignIndex - ascendantSignIndex + 12) % 12) + 1;

        return new PlanetPosition(
                planetName,
                longitude,
                ZODIAC_SIGNS[planetSignIndex],
                houseNumber
        );
    }

    private String getZodiacSign(double longitude) {
        return ZODIAC_SIGNS[getSignIndex(longitude)];
    }

    private int getSignIndex(double longitude) {
        return Math.min(
                11,
                (int) (normalizeLongitude(longitude) / 30.0)
        );
    }

    private double normalizeLongitude(double longitude) {
        return ((longitude % 360.0) + 360.0) % 360.0;
    }
}
