package com.astroguide.backend.astrology.service;

import com.astroguide.backend.astrology.engine.AstrologyEngine;
import com.astroguide.backend.astrology.model.BirthChart;
import com.astroguide.backend.birthprofile.BirthProfile;
import com.astroguide.backend.birthprofile.BirthProfileRepository;
import com.astroguide.backend.birthprofile.exception.BirthProfileNotFoundException;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BirthChartService {

    private final BirthProfileRepository birthProfileRepository;
    private final AstrologyEngine astrologyEngine;

    public BirthChartService(
            BirthProfileRepository birthProfileRepository,
            AstrologyEngine astrologyEngine) {
        this.birthProfileRepository = birthProfileRepository;
        this.astrologyEngine = astrologyEngine;
    }

    public BirthChart generateChart(Long birthProfileId, Long userId) {

        BirthProfile profile = birthProfileRepository
                .findByIdAndUser_Id(birthProfileId, userId)
                .orElseThrow(() ->
                        new BirthProfileNotFoundException(birthProfileId));

        return astrologyEngine.calculateBirthChart(profile);
    }
}
