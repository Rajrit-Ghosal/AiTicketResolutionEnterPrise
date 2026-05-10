# Architecture

## Why This MVP Starts Without Elasticsearch

The first goal is to understand the product flow:

```text
New INC/RITM
-> find similar solved cases
-> use those cases as evidence
-> predict root cause and next steps
```

Elasticsearch, embeddings, Confluence, and LLM reasoning are important, but they are upgrades to this base flow. Starting with in-memory retrieval makes the moving parts easier to see.

## Current Request Flow

```text
POST /api/predictions
-> PredictionController
-> PredictionService
-> CaseRetriever
-> TicketCaseRepository
-> data/cases.json
-> PredictionResponse
```

## Current Modules

```text
controller
  PredictionController receives API requests.

service
  PredictionService orchestrates the prediction flow.

retrieval
  CaseRetriever scores historical tickets and returns the best matches.

repository
  TicketCaseRepository loads dummy historical tickets from JSON.

model
  Request, response, historical case, and similar-case records.
```

## Current Data Source

The file `src/main/resources/data/cases.json` simulates the Excel sheet that developers will eventually maintain or export from ServiceNow.

Each case contains:

- ticket ID
- ticket type
- service name
- environment
- issue summary
- error signature
- root cause
- resolution steps
- references

## Future Production Design

```text
Excel / ServiceNow export
-> ingestion pipeline
-> Elasticsearch cases index

Confluence pages
-> chunking pipeline
-> Elasticsearch knowledge index

User INC/RITM
-> query parser
-> hybrid search
-> re-ranker
-> LLM reasoning
-> prediction with sources
-> feedback storage
```

## Upgrade Sequence

1. Add Elasticsearch and move `cases.json` into a `cases` index.
2. Add keyword filtering by service, ticket type, and environment.
3. Add embeddings for semantic similarity.
4. Add Confluence page chunks as a second knowledge source.
5. Add an LLM layer to synthesize the final answer.
6. Add feedback so the system learns which predictions worked.
