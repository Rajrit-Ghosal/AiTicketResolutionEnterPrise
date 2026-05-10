package com.techAIRG.ticket_resolution_ai.model;

import java.util.List;

public record SimilarCase(
        String ticketId,
        String ticketType,
        String serviceName,
        String issueSummary,
        String rootCause,
        List<String> resolutionSteps,
        List<String> references,
        double score
) {
}
