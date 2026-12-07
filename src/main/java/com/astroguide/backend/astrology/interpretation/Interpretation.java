package com.astroguide.backend.astrology.interpretation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class Interpretation {

    private InterpretationCategory category;

    private String title;

    private String description;

    private String planetName;

    private String zodiacSign;

    private Integer houseNumber;
}