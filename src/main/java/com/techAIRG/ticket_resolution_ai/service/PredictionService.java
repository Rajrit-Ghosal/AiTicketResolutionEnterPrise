package com.techAIRG.ticket_resolution_ai.service;


import com.techAIRG.ticket_resolution_ai.model.PredictionRequest;
import com.techAIRG.ticket_resolution_ai.model.PredictionResponse;
import com.techAIRG.ticket_resolution_ai.model.SimilarCase;
import com.techAIRG.ticket_resolution_ai.retrieval.CaseRetriever;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PredictionService {

    private final CaseRetriever caseRetriever;

    public PredictionService(CaseRetriever caseRetriever) {
        this.caseRetriever = caseRetriever;
    }

    public PredictionResponse predict(PredictionRequest request) {

        //will be done by Retrieval pipeline from ElasticSearch(future)
        List<SimilarCase> similarCases = caseRetriever.findSimilarCases(request);


        //will be ignored when introduce LLM reasoning
        if (similarCases.isEmpty()) {
            return new PredictionResponse(
                    "Unknown. No similar historical case found.",
                    List.of("Ask the user for logs, service name, environment, and recent change details."),
                    20,
                    List.of(),
                    List.of("This is a low-confidence answer because the local knowledge base had no match.")
            );
        }

        //getting the most predictive case on the list and give response back
        SimilarCase bestCase = similarCases.getFirst();

        return new PredictionResponse(
                bestCase.rootCause(),
                bestCase.resolutionSteps(),
                confidenceFromScore(bestCase.score()),
                similarCases,//-->ranked similar cases based on non-llm logic
                List.of(
                        "MVP response is based on similar historical tickets only.",
                        "Next upgrades will add Confluence retrieval, Elasticsearch hybrid search, and LLM reasoning."
                )
        );
    }


    //will be replaced by LLM model confidence score
    private int confidenceFromScore(double score) {
        int confidence = (int) Math.round(45 + (score * 5));
        return Math.max(25, Math.min(confidence, 90));
    }
}
