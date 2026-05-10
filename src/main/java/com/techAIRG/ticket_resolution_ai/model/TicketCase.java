package com.techAIRG.ticket_resolution_ai.model;

import java.util.List;

public record TicketCase(
        String ticketId,
        String ticketType,
        String serviceName,
        String environment,
        String issueSummary,
        String errorSignature,
        String rootCause,
        List<String> resolutionSteps,
        List<String> references
) {
}
