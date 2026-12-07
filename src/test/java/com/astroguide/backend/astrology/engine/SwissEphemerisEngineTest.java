package com.astroguide.backend.astrology.engine;

import com.astroguide.backend.astrology.model.BirthChart;
import com.astroguide.backend.astrology.nakshatra.NakshatraCalculator;
import com.astroguide.backend.birthprofile.BirthProfile;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SwissEphemerisEngineTest {

    private final SwissEphemerisEngine engine =
            new SwissEphemerisEngine(new NakshatraCalculator());

    @Test
    void shouldCalculateBirthChartForValidBirthProfile() {

        BirthProfile profile = mock(BirthProfile.class);

        when(profile.getId()).thenReturn(1L);
        when(profile.getBirthDate())
                .thenReturn(LocalDate.of(2000, 1, 1));
        when(profile.getBirthTime())
                .thenReturn(LocalTime.of(12, 0));
        when(profile.isBirthTimeKnown()).thenReturn(true);
        when(profile.getTimeZoneId()).thenReturn("Asia/Kolkata");

        BirthChart birthChart = engine.calculateBirthChart(profile);

        assertNotNull(birthChart);
        assertNotNull(birthChart.getNakshatra());
        assertTrue(birthChart.getNakshatraPada() >= 1);
        assertTrue(birthChart.getNakshatraPada() <= 4);
        assertNotNull(birthChart.getNakshatraLord());
    }

    @Test
    void shouldThrowExceptionWhenBirthTimeIsUnknown() {

        BirthProfile profile = mock(BirthProfile.class);

        when(profile.getBirthTime()).thenReturn(null);
        when(profile.isBirthTimeKnown()).thenReturn(false);

        assertThrows(
                IllegalArgumentException.class,
                () -> engine.calculateBirthChart(profile)
        );
    }

    @Test
    void shouldConvertIndianBirthTimeToUtc() {

        LocalDate birthDate = LocalDate.of(2006, 10, 24);
        LocalTime birthTime = LocalTime.of(12, 0);
        ZoneId birthZone = ZoneId.of("Asia/Kolkata");

        ZonedDateTime utcDateTime = SwissEphemerisEngine.toUtc(
                birthDate,
                birthTime,
                birthZone
        );

        assertEquals(
                ZonedDateTime.of(
                        2006, 10, 24,
                        6, 30, 0, 0,
                        ZoneId.of("UTC")
                ),
                utcDateTime
        );
    }
}