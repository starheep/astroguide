
package com.astroguide.backend.astrology.interpretation;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class LifePrediction {

    private Long birthProfileId;

    private String overallSummary;

    private List<PredictionSection> sections;

    @Data
    @NoArgsConstructor
    @AllArgsConstructor
    public static class PredictionSection {

        private InterpretationCategory category;

        private String title;

        private String summary;

        private List<Interpretation> supportingInterpretations;
    }
}
