package com.astroguide.backend.astrology.engine;

import com.astroguide.backend.astrology.model.BirthChart;
import com.astroguide.backend.birthprofile.BirthProfile;

public interface AstrologyEngine {

    BirthChart calculateBirthChart(BirthProfile birthProfile);
}
