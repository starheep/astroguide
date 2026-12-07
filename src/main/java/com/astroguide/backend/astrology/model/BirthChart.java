package com.astroguide.backend.astrology.model;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BirthChart {

    private Long birthProfileId;

    private String ascendantSign;

    private List<PlanetPosition> planetaryPositions;

    private String nakshatra;

    private Integer nakshatraPada;

    private String nakshatraLord;
}
