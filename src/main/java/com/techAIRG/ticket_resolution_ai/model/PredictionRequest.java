package com.techAIRG.ticket_resolution_ai.model;

import jakarta.validation.constraints.NotBlank;

public record PredictionRequest(
        @NotBlank(message = "description is required")
        String description,
        String serviceName,
        String ticketType,
        String environment
) {
}
