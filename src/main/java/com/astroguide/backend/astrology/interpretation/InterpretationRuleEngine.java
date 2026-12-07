
package com.astroguide.backend.astrology.interpretation;

import com.astroguide.backend.astrology.model.BirthChart;
import com.astroguide.backend.astrology.model.PlanetPosition;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Component
public class InterpretationRuleEngine {

    private final PlanetaryStrengthAnalyzer planetaryStrengthAnalyzer;

    public InterpretationRuleEngine(
            PlanetaryStrengthAnalyzer planetaryStrengthAnalyzer) {
        this.planetaryStrengthAnalyzer = planetaryStrengthAnalyzer;
    }

    private static final Map<String, String> ASCENDANT_RULES = Map.ofEntries(
            Map.entry("Aries", "You may approach life with initiative, independence and a willingness to take on challenges. Developing patience can help balance your naturally action-oriented approach."),
            Map.entry("Taurus", "You may value stability, reliability and long-term security. Patience and persistence can become important strengths in your personal and professional life."),
            Map.entry("Gemini", "Curiosity, communication and adaptability may play an important role in your personality. You may enjoy learning, exchanging ideas and exploring different interests."),
            Map.entry("Cancer", "Emotional awareness, sensitivity and nurturing tendencies may influence how you approach relationships and personal decisions. A sense of security may be particularly important."),
            Map.entry("Leo", "Creativity, confidence and self-expression may be prominent themes in your personality. You may appreciate opportunities to lead, contribute and make a meaningful impact."),
            Map.entry("Virgo", "You may approach situations analytically, with attention to detail and a preference for practical solutions. Learning to balance perfectionism with flexibility can be valuable."),
            Map.entry("Libra", "Cooperation, diplomacy and harmony may influence your interactions. You may naturally consider different perspectives when making decisions."),
            Map.entry("Scorpio", "You may approach life with intensity, determination and a desire to understand things deeply. Privacy, trust and personal transformation may be recurring themes."),
            Map.entry("Sagittarius", "Exploration, learning and personal freedom may be important motivations. You may be drawn towards new experiences, philosophical questions and broader perspectives."),
            Map.entry("Capricorn", "Discipline, responsibility and long-term ambition may shape your approach to life. You may prefer building progress through consistent effort."),
            Map.entry("Aquarius", "Independent thinking, originality and broader social ideas may influence your personality. You may prefer approaches that allow you to think beyond conventional expectations."),
            Map.entry("Pisces", "Imagination, empathy and introspection may be important parts of your personality. Maintaining practical boundaries can help you balance sensitivity with everyday responsibilities.")
    );

    private static final Map<String, String> MOON_RULES = Map.ofEntries(
            Map.entry("Aries", "Your emotional responses may be direct and energetic. You may prefer addressing feelings through action rather than prolonged uncertainty."),
            Map.entry("Taurus", "Emotional stability, familiarity and comfort may be important to your inner nature. You may appreciate dependable relationships and predictable environments."),
            Map.entry("Gemini", "You may process emotions through communication, curiosity and reflection. Expressing your thoughts can help you understand your feelings."),
            Map.entry("Cancer", "You may be emotionally sensitive and strongly connected to family, memories and personal relationships. Emotional security may be an important need."),
            Map.entry("Leo", "Warmth, generosity and appreciation may influence your emotional expression. Feeling valued and having opportunities for creative expression may matter to you."),
            Map.entry("Virgo", "You may process emotions practically and analytically. Organising your thoughts and helping others may provide a sense of emotional balance."),
            Map.entry("Libra", "Harmony, companionship and cooperation may be important for emotional comfort. You may prefer resolving disagreements through conversation."),
            Map.entry("Scorpio", "Your emotional nature may be intense, private and deeply reflective. Trust and emotional honesty may be particularly important in close relationships."),
            Map.entry("Sagittarius", "Optimism, freedom and exploration may influence your emotional outlook. You may feel more comfortable when you have room to grow and discover."),
            Map.entry("Capricorn", "You may approach emotions with restraint and responsibility. Building trust gradually and maintaining stability may be important to you."),
            Map.entry("Aquarius", "You may value emotional independence and an objective perspective. You might prefer understanding feelings intellectually before expressing them."),
            Map.entry("Pisces", "Empathy, imagination and emotional sensitivity may be prominent. Healthy boundaries can help you avoid becoming overwhelmed by others' emotions.")
    );

    private static final Map<String, String> SUN_RULES = Map.ofEntries(
            Map.entry("Aries", "Initiative, courage and leadership may be important themes in your sense of identity. You may prefer taking action and creating your own opportunities."),
            Map.entry("Taurus", "Persistence, reliability and a practical approach may shape how you pursue personal goals. You may value steady progress over unnecessary risk."),
            Map.entry("Gemini", "Communication, intellectual curiosity and adaptability may influence your ambitions. Learning and exchanging ideas may help you express your abilities."),
            Map.entry("Cancer", "Protectiveness, family connections and emotional values may influence your identity. You may value creating a secure environment for yourself and others."),
            Map.entry("Leo", "Creativity, confidence and self-expression may be important to your sense of purpose. Recognition and meaningful contribution may motivate you."),
            Map.entry("Virgo", "Practical intelligence, service and attention to detail may shape your approach to responsibilities. You may find satisfaction in improving systems and solving problems."),
            Map.entry("Libra", "Fairness, cooperation and balanced decision-making may influence your goals. You may appreciate environments built around mutual respect."),
            Map.entry("Scorpio", "Determination, persistence and transformation may be recurring themes. You may prefer pursuing meaningful goals with focus and depth."),
            Map.entry("Sagittarius", "Learning, exploration and personal development may influence your ambitions. You may seek opportunities that broaden your understanding of the world."),
            Map.entry("Capricorn", "Discipline, ambition and responsibility may play a central role in your goals. You may value achievement built through sustained effort."),
            Map.entry("Aquarius", "Original thinking, independence and social ideals may influence your identity. You may be interested in ideas that challenge conventional approaches."),
            Map.entry("Pisces", "Imagination, compassion and idealism may shape your sense of purpose. Creative and meaningful pursuits may be especially appealing.")
    );

    private static final Map<String, String> PLANET_THEMES = Map.ofEntries(
            Map.entry("Sun", "identity, confidence, authority and personal purpose"),
            Map.entry("Moon", "emotions, mental patterns, comfort and adaptability"),
            Map.entry("Mars", "energy, courage, initiative and determination"),
            Map.entry("Mercury", "communication, reasoning, learning and analytical ability"),
            Map.entry("Jupiter", "wisdom, expansion, guidance and personal growth"),
            Map.entry("Venus", "relationships, harmony, creativity and material comforts"),
            Map.entry("Saturn", "discipline, responsibility, patience and long-term effort"),
            Map.entry("Rahu", "ambition, unconventional interests and desire for achievement"),
            Map.entry("Ketu", "introspection, detachment, research and spiritual interests")
    );

    private static final Map<Integer, String> HOUSE_THEMES = Map.ofEntries(
            Map.entry(1, "identity, physical presence, personality and personal direction"),
            Map.entry(2, "family, speech, savings, accumulated resources and personal values"),
            Map.entry(3, "communication, courage, initiative, practical skills and self-effort"),
            Map.entry(4, "home, family environment, emotional foundations and property"),
            Map.entry(5, "education, intelligence, creativity, learning and self-expression"),
            Map.entry(6, "daily responsibilities, service, competition, obstacles and wellbeing"),
            Map.entry(7, "marriage, committed relationships, partnerships and cooperation"),
            Map.entry(8, "transformation, research, shared resources and unexpected changes"),
            Map.entry(9, "higher education, philosophy, beliefs, mentors and long-distance journeys"),
            Map.entry(10, "career, professional responsibilities, reputation and public contribution"),
            Map.entry(11, "income, achievements, friendships, networks and long-term aspirations"),
            Map.entry(12, "expenses, foreign connections, solitude, introspection and spiritual interests")
    );

    private static final Map<Integer, InterpretationCategory> HOUSE_CATEGORIES =
            Map.ofEntries(
                    Map.entry(1, InterpretationCategory.PERSONALITY),
                    Map.entry(2, InterpretationCategory.FINANCE),
                    Map.entry(3, InterpretationCategory.PERSONALITY),
                    Map.entry(4, InterpretationCategory.GENERAL),
                    Map.entry(5, InterpretationCategory.EDUCATION),
                    Map.entry(6, InterpretationCategory.HEALTH),
                    Map.entry(7, InterpretationCategory.RELATIONSHIPS),
                    Map.entry(8, InterpretationCategory.GENERAL),
                    Map.entry(9, InterpretationCategory.EDUCATION),
                    Map.entry(10, InterpretationCategory.CAREER),
                    Map.entry(11, InterpretationCategory.FINANCE),
                    Map.entry(12, InterpretationCategory.GENERAL)
            );

    private static final List<String> ZODIAC_SIGNS = List.of(
            "Aries", "Taurus", "Gemini", "Cancer",
            "Leo", "Virgo", "Libra", "Scorpio",
            "Sagittarius", "Capricorn", "Aquarius", "Pisces"
    );

    private static final Map<String, String> SIGN_LORDS = Map.ofEntries(
            Map.entry("Aries", "Mars"),
            Map.entry("Taurus", "Venus"),
            Map.entry("Gemini", "Mercury"),
            Map.entry("Cancer", "Moon"),
            Map.entry("Leo", "Sun"),
            Map.entry("Virgo", "Mercury"),
            Map.entry("Libra", "Venus"),
            Map.entry("Scorpio", "Mars"),
            Map.entry("Sagittarius", "Jupiter"),
            Map.entry("Capricorn", "Saturn"),
            Map.entry("Aquarius", "Saturn"),
            Map.entry("Pisces", "Jupiter")
    );

    public List<Interpretation> generateBasicInterpretations(BirthChart chart) {

        if (chart == null) {
            throw new IllegalArgumentException("Birth chart is required.");
        }

        List<Interpretation> interpretations = new ArrayList<>();

        addAscendantInterpretation(chart, interpretations);

        addPlanetSignInterpretation(
                chart,
                interpretations,
                "Moon",
                MOON_RULES,
                "Moon Sign and Emotional Nature"
        );

        addPlanetSignInterpretation(
                chart,
                interpretations,
                "Sun",
                SUN_RULES,
                "Sun Sign and Core Identity"
        );

        addPlanetHouseInterpretations(chart, interpretations);
        addHouseLordInterpretations(chart, interpretations);

        return interpretations;
    }

    private void addAscendantInterpretation(
            BirthChart chart,
            List<Interpretation> interpretations) {

        String sign = chart.getAscendantSign();

        if (sign == null || sign.isBlank()) {
            return;
        }

        String description = findSignRule(ASCENDANT_RULES, sign);

        if (description == null) {
            return;
        }

        interpretations.add(new Interpretation(
                InterpretationCategory.PERSONALITY,
                "Ascendant and Personality",
                description,
                null,
                sign,
                null
        ));
    }

    private void addPlanetSignInterpretation(
            BirthChart chart,
            List<Interpretation> interpretations,
            String planetName,
            Map<String, String> rules,
            String title) {

        if (chart.getPlanetaryPositions() == null) {
            return;
        }

        chart.getPlanetaryPositions().stream()
                .filter(position -> position != null
                        && planetName.equalsIgnoreCase(position.getPlanetName()))
                .findFirst()
                .ifPresent(position -> {

                    String description = findSignRule(
                            rules,
                            position.getZodiacSign()
                    );

                    if (description == null) {
                        return;
                    }

                    description = appendDignityText(description, position);

                    interpretations.add(new Interpretation(
                            InterpretationCategory.PERSONALITY,
                            title,
                            description,
                            position.getPlanetName(),
                            position.getZodiacSign(),
                            position.getHouseNumber()
                    ));
                });
    }

    private void addPlanetHouseInterpretations(
            BirthChart chart,
            List<Interpretation> interpretations) {

        if (chart.getPlanetaryPositions() == null) {
            return;
        }

        for (PlanetPosition position : chart.getPlanetaryPositions()) {

            if (position == null || position.getPlanetName() == null) {
                continue;
            }

            Integer houseNumber = position.getHouseNumber();

            if (houseNumber == null || houseNumber < 1 || houseNumber > 12) {
                continue;
            }

            String planetName = normalizePlanetName(position.getPlanetName());

            String planetTheme = PLANET_THEMES.get(planetName);
            String houseTheme = HOUSE_THEMES.get(houseNumber);
            InterpretationCategory category = HOUSE_CATEGORIES.get(houseNumber);

            if (planetTheme == null || houseTheme == null || category == null) {
                continue;
            }

            String description = buildPlanetHouseDescription(
                    planetName,
                    planetTheme,
                    houseTheme,
                    position.getZodiacSign(),
                    houseNumber
            );

            description = appendDignityText(description, position);

            interpretations.add(new Interpretation(
                    category,
                    planetName + " in " + getOrdinal(houseNumber) + " House",
                    description,
                    planetName,
                    position.getZodiacSign(),
                    houseNumber
            ));
        }
    }

    private void addHouseLordInterpretations(
            BirthChart chart,
            List<Interpretation> interpretations) {

        if (chart.getAscendantSign() == null
                || chart.getPlanetaryPositions() == null) {
            return;
        }

        int ascendantIndex = -1;

        for (int i = 0; i < ZODIAC_SIGNS.size(); i++) {
            if (ZODIAC_SIGNS.get(i).equalsIgnoreCase(
                    chart.getAscendantSign().trim())) {
                ascendantIndex = i;
                break;
            }
        }

        if (ascendantIndex == -1) {
            return;
        }

        for (int house = 1; house <= 12; house++) {

            int signIndex = (ascendantIndex + house - 1) % 12;
            String houseSign = ZODIAC_SIGNS.get(signIndex);

            String houseLord = SIGN_LORDS.get(houseSign);

            if (houseLord == null) {
                continue;
            }

            PlanetPosition lordPosition =
                    chart.getPlanetaryPositions().stream()
                            .filter(position -> position != null
                                    && position.getPlanetName() != null
                                    && houseLord.equalsIgnoreCase(
                                    position.getPlanetName().trim()))
                            .findFirst()
                            .orElse(null);

            if (lordPosition == null) {
                continue;
            }

            Integer lordPlacementHouse = lordPosition.getHouseNumber();

            // The direct planetary placement already covers this case.
            // Avoid generating a repetitive interpretation when a house
            // lord occupies the same house it rules.
            if (lordPlacementHouse != null
                    && lordPlacementHouse == house) {
                continue;
            }

            String ruledHouseTheme = HOUSE_THEMES.get(house);

            String placementHouseTheme =
                    lordPlacementHouse == null
                            ? null
                            : HOUSE_THEMES.get(lordPlacementHouse);

            InterpretationCategory category = HOUSE_CATEGORIES.get(house);

            if (ruledHouseTheme == null || category == null) {
                continue;
            }

            String description =
                    "In traditional Vedic astrology, the "
                            + getOrdinal(house)
                            + " house is associated with "
                            + ruledHouseTheme
                            + " and is ruled by "
                            + houseLord
                            + ", which represents "
                            + PLANET_THEMES.get(houseLord)
                            + ".";

            if (lordPlacementHouse != null
                    && placementHouseTheme != null) {

                description += " With its ruler placed in the "
                        + getOrdinal(lordPlacementHouse)
                        + " house, these themes are traditionally interpreted "
                        + "in connection with "
                        + placementHouseTheme
                        + ".";
            } else {
                description += " The ruler's placement is one factor "
                        + "to consider when interpreting this area of life.";
            }

            description = appendDignityText(description, lordPosition);

            description += " This placement should be considered alongside "
                    + "the complete birth chart.";

            interpretations.add(new Interpretation(
                    category,
                    getOrdinal(house) + " House Lord: "
                            + houseLord + " in "
                            + (lordPlacementHouse == null
                            ? "an unspecified house"
                            : getOrdinal(lordPlacementHouse) + " House"),
                    description,
                    houseLord,
                    lordPosition.getZodiacSign(),
                    lordPlacementHouse
            ));
        }
    }

    private String appendDignityText(
            String description,
            PlanetPosition position) {

        String dignity = planetaryStrengthAnalyzer.analyzeDignity(position);

        // Neutral and unknown classifications do not add useful
        // information, so they are intentionally omitted.
        if ("NEUTRAL".equals(dignity) || "UNKNOWN".equals(dignity)) {
            return description;
        }

        String dignityDescription =
                planetaryStrengthAnalyzer.getDignityDescription(dignity);

        if (dignityDescription == null || dignityDescription.isBlank()) {
            return description;
        }

        return description + " " + dignityDescription;
    }

    private String buildPlanetHouseDescription(
            String planetName,
            String planetTheme,
            String houseTheme,
            String zodiacSign,
            int houseNumber) {

        String description = "In traditional Vedic astrology, "
                + planetName
                + " represents "
                + planetTheme
                + ". Its placement in the "
                + getOrdinal(houseNumber)
                + " house brings these themes into the areas of "
                + houseTheme
                + ".";

        if (zodiacSign != null && !zodiacSign.isBlank()) {
            description += " Its position in "
                    + zodiacSign
                    + " adds another layer to this traditional interpretation.";
        }

        description += " This is one factor in understanding the birth chart "
                + "and should not be interpreted in isolation.";

        return description;
    }

    private String findSignRule(
            Map<String, String> rules,
            String sign) {

        if (sign == null || sign.isBlank()) {
            return null;
        }

        return rules.entrySet().stream()
                .filter(entry -> entry.getKey().equalsIgnoreCase(sign.trim()))
                .map(Map.Entry::getValue)
                .findFirst()
                .orElse(null);
    }

    private String normalizePlanetName(String planetName) {

        if (planetName == null || planetName.isBlank()) {
            return "";
        }

        String normalized = planetName.trim();

        return PLANET_THEMES.keySet().stream()
                .filter(name -> name.equalsIgnoreCase(normalized))
                .findFirst()
                .orElse(normalized);
    }

    private String getOrdinal(int number) {

        return switch (number) {
            case 1 -> "1st";
            case 2 -> "2nd";
            case 3 -> "3rd";
            default -> number + "th";
        };
    }
}
