# s-brain — a local-first second brain

Captures *everything that happens in a day* and turns it into a searchable,
AI-queryable knowledge base — running entirely on your own machine.

- **Markdown vault** (`vault/`) is the source of truth for curated knowledge.
- **Event log** (local Postgres) is the source of truth for the raw timeline.
- The **index** (embeddings, full-text, graph) is *derived* — delete it and rebuild
  it from the two sources at any time.

See [`docs/ARCHITECTURE.md`](docs/ARCHITECTURE.md) for the full design and the
reasoning behind every choice, and [`docs/VAULT-CONVENTIONS.md`](docs/VAULT-CONVENTIONS.md)
for how notes are structured.

## Layout

```
vault/      Markdown knowledge vault (git-tracked, Obsidian/Logseq-compatible)
backend/    Java 21 + Spring Boot — connectors, ingestion, AI enrichment, REST API
frontend/   React + Vite + TypeScript — timeline, search, chat, graph UI
docs/       Architecture & conventions
docker-compose.yml   Local Postgres+pgvector and Ollama
```

## Quick start (local)

```bash
# 1. infrastructure: Postgres+pgvector + Ollama
docker compose up -d
docker compose exec ollama ollama pull nomic-embed-text   # local embedding model

# 2. backend
cp backend/.env.example backend/.env        # add ANTHROPIC_API_KEY
cd backend && mvn spring-boot:run

# 3. frontend
cd frontend && npm install && npm run dev
```

## Status

This is a **scaffold**: the structure, architecture, domain model, and infrastructure
are in place. Connector implementations, the AI enrichment pipeline, and the full UI
are intentionally left as follow-up work — see "Roadmap" in `docs/ARCHITECTURE.md`.
