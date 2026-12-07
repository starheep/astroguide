package com.astroguide.backend.astrology.interpretation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class InterpretationResult {

    private Long birthProfileId;

    private String ascendantSign;

    private String moonSign;

    private String sunSign;

    private List<Interpretation> interpretations;
}
