package com.techAIRG.ticket_resolution_ai.repository;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.techAIRG.ticket_resolution_ai.model.TicketCase;
import jakarta.annotation.PostConstruct;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Repository;

import java.io.IOException;
import java.util.List;

@Repository
public class TicketCaseRepository {

    private final ObjectMapper objectMapper;
    private final Resource casesResource;
    private List<TicketCase> cases = List.of();

    public TicketCaseRepository(
            ObjectMapper objectMapper,
            @Value("${app.data.cases-path}") Resource casesResource
    ) {
        this.objectMapper = objectMapper;
        this.casesResource = casesResource;
    }

    @PostConstruct
    void loadCases() throws IOException {
        cases = objectMapper.readValue(
                casesResource.getInputStream(),
                new TypeReference<>() {
                }
        );
    }

    public List<TicketCase> findAll() {
        return cases;
    }
}
