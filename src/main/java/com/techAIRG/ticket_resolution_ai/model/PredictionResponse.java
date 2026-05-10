package com.techAIRG.ticket_resolution_ai.model;

import java.util.List;

public record PredictionResponse(
        String predictedRootCause,
        List<String> recommendedSteps,
        int confidence,
        List<SimilarCase> similarCases,
        List<String> notes
) {
}
