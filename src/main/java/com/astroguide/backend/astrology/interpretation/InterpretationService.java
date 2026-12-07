package com.astroguide.backend.astrology.interpretation;

import com.astroguide.backend.astrology.model.BirthChart;
import com.astroguide.backend.astrology.service.BirthChartService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class InterpretationService {

    private final BirthChartService birthChartService;
    private final InterpretationRuleEngine interpretationRuleEngine;

    public InterpretationService(
            BirthChartService birthChartService,
            InterpretationRuleEngine interpretationRuleEngine) {

        this.birthChartService = birthChartService;
        this.interpretationRuleEngine = interpretationRuleEngine;
    }

    public InterpretationResult generateInterpretation(
            Long birthProfileId,
            Long userId) {

        BirthChart chart = birthChartService.generateChart(
                birthProfileId,
                userId
        );

        List<Interpretation> interpretations =
                interpretationRuleEngine.generateBasicInterpretations(chart);

        String moonSign = findPlanetSign(chart, "Moon");
        String sunSign = findPlanetSign(chart, "Sun");

        return new InterpretationResult(
                chart.getBirthProfileId(),
                chart.getAscendantSign(),
                moonSign,
                sunSign,
                interpretations
        );
    }

    private String findPlanetSign(BirthChart chart, String planetName) {

        if (chart.getPlanetaryPositions() == null) {
            return null;
        }

        return chart.getPlanetaryPositions().stream()
                .filter(position -> position != null
                        && planetName.equalsIgnoreCase(position.getPlanetName()))
                .map(position -> position.getZodiacSign())
                .findFirst()
                .orElse(null);
    }
}
