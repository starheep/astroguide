
package com.astroguide.backend.astrology.interpretation;

import com.astroguide.backend.astrology.model.BirthChart;
import com.astroguide.backend.astrology.service.BirthChartService;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LifePredictionService {

    private final BirthChartService birthChartService;
    private final InterpretationRuleEngine interpretationRuleEngine;

    public LifePredictionService(
            BirthChartService birthChartService,
            InterpretationRuleEngine interpretationRuleEngine) {

        this.birthChartService = birthChartService;
        this.interpretationRuleEngine = interpretationRuleEngine;
    }

    public LifePrediction generateLifePrediction(
            Long birthProfileId,
            Long userId) {

        BirthChart chart = birthChartService.generateChart(
                birthProfileId,
                userId
        );

        List<Interpretation> interpretations =
                interpretationRuleEngine.generateBasicInterpretations(chart);

        Map<InterpretationCategory, List<Interpretation>> grouped =
                interpretations.stream()
                        .filter(item -> item.getCategory() != null)
                        .collect(Collectors.groupingBy(
                                Interpretation::getCategory
                        ));

        List<LifePrediction.PredictionSection> sections =
                new ArrayList<>();

        for (InterpretationCategory category :
                InterpretationCategory.values()) {

            List<Interpretation> categoryInterpretations =
                    grouped.getOrDefault(category, List.of());

            sections.add(new LifePrediction.PredictionSection(
                    category,
                    getTitle(category),
                    buildSummary(category, categoryInterpretations),
                    categoryInterpretations
            ));
        }

        return new LifePrediction(
                chart.getBirthProfileId(),
                buildOverallSummary(chart, interpretations),
                sections
        );
    }

    private String getTitle(InterpretationCategory category) {

        return switch (category) {
            case PERSONALITY -> "Personality and Nature";
            case CAREER -> "Career and Professional Life";
            case EDUCATION -> "Education and Learning";
            case RELATIONSHIPS -> "Love and Relationships";
            case FINANCE -> "Finance and Wealth";
            case HEALTH -> "Health and Wellbeing";
            case GENERAL -> "General Life Outlook";
        };
    }

    private String buildSummary(
            InterpretationCategory category,
            List<Interpretation> interpretations) {

        if (interpretations.isEmpty()) {
            return "There is currently insufficient chart interpretation "
                    + "data for this area. This does not indicate a negative "
                    + "outcome; the current interpretation rules simply "
                    + "do not provide enough information.";
        }

        return switch (category) {
            case PERSONALITY -> buildPersonalitySummary(interpretations);
            case CAREER -> buildCareerSummary(interpretations);
            case EDUCATION -> buildEducationSummary(interpretations);
            case RELATIONSHIPS -> buildRelationshipSummary(interpretations);
            case FINANCE -> buildFinanceSummary(interpretations);
            case HEALTH -> buildHealthSummary(interpretations);
            case GENERAL -> buildGeneralSummary(interpretations);
        };
    }

    private String buildPersonalitySummary(
            List<Interpretation> interpretations) {

        List<Interpretation> selected = select(
                interpretations,
                "Ascendant",
                "Moon Sign",
                "Sun Sign"
        );

        if (selected.isEmpty()) {
            selected = interpretations.stream()
                    .limit(2)
                    .toList();
        }

        return "Your personality reading combines your ascendant, "
                + "emotional nature and sense of identity. "
                + indicatorSummary(selected)
                + " Together, these placements offer traditional Vedic "
                + "perspectives on your temperament, emotional responses "
                + "and personal outlook.";
    }

    private String buildCareerSummary(
            List<Interpretation> interpretations) {

        List<Interpretation> selected = select(
                interpretations,
                "10th House"
        );

        if (selected.isEmpty()) {
            selected = interpretations.stream()
                    .limit(2)
                    .toList();
        }

        return "Your career reading focuses on professional direction, "
                + "responsibility and ambition. "
                + indicatorSummary(selected)
                + " These indicators are traditionally considered when "
                + "interpreting professional interests, working style "
                + "and career development.";
    }

    private String buildEducationSummary(
            List<Interpretation> interpretations) {

        List<Interpretation> selected = select(
                interpretations,
                "5th House",
                "9th House"
        );

        if (selected.isEmpty()) {
            selected = interpretations.stream()
                    .limit(2)
                    .toList();
        }

        return "Your education reading considers learning, intelligence "
                + "and the pursuit of knowledge. "
                + indicatorSummary(selected)
                + " These placements offer traditional perspectives "
                + "on learning interests, higher education and "
                + "personal development.";
    }

    private String buildRelationshipSummary(
            List<Interpretation> interpretations) {

        List<Interpretation> selected = select(
                interpretations,
                "7th House"
        );

        if (selected.isEmpty()) {
            selected = interpretations.stream()
                    .limit(2)
                    .toList();
        }

        return "Your relationship reading explores partnership, "
                + "cooperation and emotional connection. "
                + indicatorSummary(selected)
                + " These indicators are traditionally considered "
                + "when interpreting relationship expectations, "
                + "commitment and communication.";
    }

    private String buildFinanceSummary(
            List<Interpretation> interpretations) {

        List<Interpretation> selected = select(
                interpretations,
                "2nd House",
                "11th House"
        );

        if (selected.isEmpty()) {
            selected = interpretations.stream()
                    .limit(2)
                    .toList();
        }

        return "Your financial reading focuses on accumulated resources, "
                + "savings, income and long-term aspirations. "
                + indicatorSummary(selected)
                + " These placements offer traditional perspectives "
                + "on financial priorities, resources and ambitions.";
    }

    private String buildHealthSummary(
            List<Interpretation> interpretations) {

        List<Interpretation> selected = select(
                interpretations,
                "6th House"
        );

        if (selected.isEmpty()) {
            selected = interpretations.stream()
                    .limit(2)
                    .toList();
        }

        return "Your wellbeing reading considers daily routines, "
                + "responsibilities and traditional astrological "
                + "indicators associated with wellbeing. "
                + indicatorSummary(selected)
                + " This is a traditional astrological interpretation, "
                + "not a medical assessment or prediction of health outcomes.";
    }

    private String buildGeneralSummary(
            List<Interpretation> interpretations) {

        List<Interpretation> selected = interpretations.stream()
                .sorted(Comparator.comparing(
                        item -> item.getHouseNumber() == null
                                ? 99
                                : item.getHouseNumber()
                ))
                .limit(3)
                .toList();

        return "Your broader life reading brings together additional "
                + "themes from your birth chart. "
                + indicatorSummary(selected)
                + " These placements offer further traditional Vedic "
                + "perspectives on personal development and life experiences.";
    }

    private List<Interpretation> select(
            List<Interpretation> interpretations,
            String... titleKeywords) {

        return interpretations.stream()
                .filter(item -> item.getTitle() != null)
                .filter(item -> {
                    String title = item.getTitle().toLowerCase();

                    for (String keyword : titleKeywords) {
                        if (title.contains(keyword.toLowerCase())) {
                            return true;
                        }
                    }

                    return false;
                })
                .limit(3)
                .toList();
    }

    private String indicatorSummary(
            List<Interpretation> interpretations) {

        if (interpretations == null || interpretations.isEmpty()) {
            return "The available chart indicators provide a limited "
                    + "basis for interpreting this area. ";
        }

        String indicators = interpretations.stream()
                .filter(item -> item.getTitle() != null
                        && !item.getTitle().isBlank())
                .map(this::formatIndicator)
                .distinct()
                .limit(3)
                .collect(Collectors.joining(", "));

        if (indicators.isBlank()) {
            return "The available chart indicators provide a limited "
                    + "basis for interpreting this area. ";
        }

        return "Key chart indicators include "
                + indicators
                + ". ";
    }

    private String formatIndicator(Interpretation interpretation) {

        StringBuilder result = new StringBuilder(
                interpretation.getTitle()
        );

        String sign = interpretation.getZodiacSign();

        if (sign != null && !sign.isBlank()) {
            result.append(" (").append(sign).append(")");
        }

        return result.toString();
    }

    private String buildOverallSummary(
            BirthChart chart,
            List<Interpretation> interpretations) {

        long interpretedAreas = interpretations.stream()
                .map(Interpretation::getCategory)
                .filter(category -> category != null)
                .distinct()
                .count();

        return "Your Vedic birth chart has "
                + (chart.getAscendantSign() == null
                ? "an unavailable ascendant"
                : chart.getAscendantSign() + " as its ascendant")
                + ". The current reading contains "
                + interpretations.size()
                + " supporting interpretations across "
                + interpretedAreas
                + " life areas. Each section combines selected chart "
                + "indicators into a concise traditional Vedic reading. "
                + "These interpretations are reflective perspectives, "
                + "not scientifically established predictions "
                + "or guaranteed outcomes.";
    }
}
