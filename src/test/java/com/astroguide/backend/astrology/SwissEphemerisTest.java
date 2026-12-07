package com.astroguide.backend.astrology;

import org.junit.jupiter.api.Test;
import swisseph.SweDate;
import swisseph.SwissEph;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class SwissEphemerisTest {

    @Test
    void shouldInitializeSwissEphemeris() {
        SwissEph swissEph = new SwissEph();

        assertNotNull(swissEph);
        System.out.println("Swiss Ephemeris initialized successfully.");

        SweDate date = new SweDate(2000, 1, 1, 12.0);
        System.out.println("Julian day: " + date.getJulDay());
    }
}