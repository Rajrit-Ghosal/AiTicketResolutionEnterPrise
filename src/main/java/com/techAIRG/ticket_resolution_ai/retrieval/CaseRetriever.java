package com.techAIRG.ticket_resolution_ai.retrieval;


import com.techAIRG.ticket_resolution_ai.model.PredictionRequest;
import com.techAIRG.ticket_resolution_ai.model.SimilarCase;
import com.techAIRG.ticket_resolution_ai.model.TicketCase;
import com.techAIRG.ticket_resolution_ai.repository.TicketCaseRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class CaseRetriever {

    private final TicketCaseRepository repository;

    public CaseRetriever(TicketCaseRepository repository) {
        this.repository = repository;
    }

    public List<SimilarCase> findSimilarCases(PredictionRequest request) {
        Set<String> queryTerms = tokenize(String.join(" ",
                valueOrEmpty(request.description()),
                valueOrEmpty(request.serviceName()),
                valueOrEmpty(request.ticketType()),
                valueOrEmpty(request.environment())
        ));

        return repository.findAll().stream()
                .map(ticketCase -> toSimilarCase(ticketCase, score(ticketCase, request, queryTerms)))
                .filter(similarCase -> similarCase.score() > 0)
                .sorted(Comparator.comparingDouble(SimilarCase::score).reversed())
                .limit(3)
                .toList();
    }

    private SimilarCase toSimilarCase(TicketCase ticketCase, double score) {
        return new SimilarCase(
                ticketCase.ticketId(),
                ticketCase.ticketType(),
                ticketCase.serviceName(),
                ticketCase.issueSummary(),
                ticketCase.rootCause(),
                ticketCase.resolutionSteps(),
                ticketCase.references(),
                Math.round(score * 100.0) / 100.0
        );
    }

    private double score(TicketCase ticketCase, PredictionRequest request, Set<String> queryTerms) {
        Set<String> caseTerms = tokenize(String.join(" ",
                ticketCase.issueSummary(),
                ticketCase.errorSignature(),
                ticketCase.rootCause(),
                ticketCase.serviceName(),
                ticketCase.ticketType(),
                ticketCase.environment()
        ));

        long termMatches = queryTerms.stream()
                .filter(caseTerms::contains)
                .count();

        double score = termMatches;

        if (matches(request.serviceName(), ticketCase.serviceName())) {
            score += 3.0;
        }
        if (matches(request.ticketType(), ticketCase.ticketType())) {
            score += 1.5;
        }
        if (matches(request.environment(), ticketCase.environment())) {
            score += 1.0;
        }

        return score;
    }

    private Set<String> tokenize(String text) {
        String normalized = text.toLowerCase(Locale.ROOT)
                .replaceAll("[^a-z0-9]+", " ")
                .trim();

        if (normalized.isBlank()) {
            return Set.of();
        }

        return Arrays.stream(normalized.split("\\s+"))
                .filter(token -> token.length() > 2)
                .collect(LinkedHashSet::new, Set::add, Set::addAll);
    }

    private boolean matches(String requestValue, String caseValue) {
        return requestValue != null
                && !requestValue.isBlank()
                && requestValue.equalsIgnoreCase(caseValue);
    }

    private String valueOrEmpty(String value) {
        return value == null ? "" : value;
    }
}
