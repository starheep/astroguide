package com.astroguide.backend.astrology.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class PlanetPosition {

    private String planetName;
    private double longitude;
    private String zodiacSign;
    private int houseNumber;
}