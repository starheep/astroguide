
package com.astroguide.backend.astrology.interpretation;

import com.astroguide.backend.astrology.model.PlanetPosition;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Set;

@Component
public class PlanetaryStrengthAnalyzer {

    private static final Map<String, String> EXALTATION_SIGNS = Map.ofEntries(
            Map.entry("Sun", "Aries"),
            Map.entry("Moon", "Taurus"),
            Map.entry("Mars", "Capricorn"),
            Map.entry("Mercury", "Virgo"),
            Map.entry("Jupiter", "Cancer"),
            Map.entry("Venus", "Pisces"),
            Map.entry("Saturn", "Libra"),
            Map.entry("Rahu", "Taurus"),
            Map.entry("Ketu", "Scorpio")
    );

    private static final Map<String, String> DEBILITATION_SIGNS = Map.ofEntries(
            Map.entry("Sun", "Libra"),
            Map.entry("Moon", "Scorpio"),
            Map.entry("Mars", "Cancer"),
            Map.entry("Mercury", "Pisces"),
            Map.entry("Jupiter", "Capricorn"),
            Map.entry("Venus", "Virgo"),
            Map.entry("Saturn", "Aries"),
            Map.entry("Rahu", "Scorpio"),
            Map.entry("Ketu", "Taurus")
    );

    private static final Map<String, Set<String>> OWN_SIGNS = Map.ofEntries(
            Map.entry("Sun", Set.of("Leo")),
            Map.entry("Moon", Set.of("Cancer")),
            Map.entry("Mars", Set.of("Aries", "Scorpio")),
            Map.entry("Mercury", Set.of("Gemini", "Virgo")),
            Map.entry("Jupiter", Set.of("Sagittarius", "Pisces")),
            Map.entry("Venus", Set.of("Taurus", "Libra")),
            Map.entry("Saturn", Set.of("Capricorn", "Aquarius")),
            Map.entry("Rahu", Set.of()),
            Map.entry("Ketu", Set.of())
    );

    public String analyzeDignity(PlanetPosition position) {

        if (position == null
                || position.getPlanetName() == null
                || position.getZodiacSign() == null) {
            return "UNKNOWN";
        }

        String planet = normalize(position.getPlanetName());
        String sign = normalize(position.getZodiacSign());

        if (planet.isBlank() || sign.isBlank()) {
            return "UNKNOWN";
        }

        if (sign.equalsIgnoreCase(
                EXALTATION_SIGNS.getOrDefault(planet, ""))) {
            return "EXALTED";
        }

        if (sign.equalsIgnoreCase(
                DEBILITATION_SIGNS.getOrDefault(planet, ""))) {
            return "DEBILITATED";
        }

        Set<String> ownSigns = OWN_SIGNS.get(planet);

        if (ownSigns != null && ownSigns.contains(sign)) {
            return "OWN_SIGN";
        }

        return "NEUTRAL";
    }

    public String getDignityDescription(String dignity) {

        if (dignity == null) {
            return "Planetary dignity could not be determined.";
        }

        return switch (dignity) {
            case "EXALTED" ->
                    "Traditionally considered a position of exaltation, "
                            + "associated with the strengthened expression of "
                            + "the planet's qualities.";

            case "DEBILITATED" ->
                    "Traditionally considered a position of debilitation, "
                            + "which may indicate challenges in expressing "
                            + "the planet's qualities.";

            case "OWN_SIGN" ->
                    "The planet occupies one of its own signs, "
                            + "traditionally associated with familiarity "
                            + "and stability in expressing its qualities.";

            case "NEUTRAL" ->
                    "The planet occupies a sign that is neither "
                            + "its traditional exaltation, debilitation "
                            + "nor own sign.";

            default ->
                    "Planetary dignity could not be determined.";
        };
    }

    private String normalize(String value) {
        return value == null ? "" : value.trim();
    }
}
