# Architecture

A personal "second brain" that captures *everything that happens in a day* and makes it
searchable and AI-queryable — running entirely on your own machine.

## Requirements that shaped this design

| Decision      | Choice |
|---------------|--------|
| Form factor   | Hybrid — Markdown files are the source of truth; an app layer indexes them |
| Capture       | Automated ingestion (calendar, email, browser, chat, location…) + bulk imports |
| AI            | Built-in — semantic search, RAG chat, auto-tagging, daily summaries |
| Privacy       | Local-first — runs entirely on the user's machine |
| AI hosting    | Hybrid — local embeddings (private index) + Claude API for chat/summaries |
| Stack         | TypeScript frontend, Java backend |

## The core principle: two sources of truth, everything else is derived

```
 CONNECTORS ─▶ INGEST ─▶ ┌── event log (Postgres)  ┐  SOURCE OF TRUTH — raw timeline
 (pull / import) normalize│                          │
                          └── Markdown vault (git)   ┘  SOURCE OF TRUTH — curated knowledge
                                       │
                          ENRICHMENT (AI) ─▶ INDEX (pgvector + full-text + graph)
                                       │            └─ DERIVED — delete & rebuild anytime
                                       │
                          QUERY / REST API ─▶ FRONTEND (timeline · search · chat · graph)
```

1. **Markdown vault** — the curated, durable knowledge layer. Plain text, git-tracked,
   openable in Obsidian/Logseq, greppable. Yours forever, with zero lock-in.
2. **Event log** — the high-volume raw "what happened" firehose, in a local Postgres table.
3. **Index** — embeddings, full-text search, and graph edges. *Derived.* A `rebuild`
   command regenerates it entirely from (1) and (2).

Why this matters: the part of the system most likely to change — embedding models, vector
databases, AI providers — is exactly the part that holds *no irreplaceable data*. Your
life's knowledge sits in plain Markdown and a simple append-only log. You can swap the
entire AI stack and lose nothing.

## 1. The Markdown vault — knowledge structure

```
vault/
  00-inbox/            unprocessed captures + imports awaiting triage
  10-journal/          time-based life log
    2026/2026-05-20.md   one daily note — auto-generated rollup, then hand-editable
  20-notes/            atomic, evergreen knowledge notes (Zettelkasten-style)
  30-entities/         graph anchors — the things your days connect to
    people/  places/  projects/  organizations/
  40-resources/        reference material, imported documents, highlights
  90-archive/          done / inactive
  _attachments/        binaries (images, pdfs)
  _templates/          note templates: daily-note, atomic-note, person, project
```

This is a deliberate blend of three proven personal-knowledge-management models, each
chosen because it solves a problem the others don't:

- **Daily notes** (`10-journal`) — life-logging's natural unit is the day. Every captured
  event has a timestamp, so it has a home. The daily note is auto-generated from the
  event log, then editable.
- **PARA-style buckets** (`00-inbox`, `20-notes`, `40-resources`, `90-archive`) — separate
  *actionable* from *reference* from *done*. Numeric prefixes give a stable, intentional
  sort order in any file browser.
- **Zettelkasten atomic notes + entities** (`20-notes`, `30-entities`) — links turn a
  pile of days into a *knowledge graph*. People, places, and projects are the join points
  that connect "what happened on Tuesday" to "what happened last year".

### Why raw events are NOT files in the vault

"Everything that happens" is enormous and mostly low-signal — hundreds of calendar pings,
emails, and browser visits a day. Writing each as a Markdown file would:

- bloat the git repository and slow every tool that walks the vault,
- drown the handful of notes that actually matter in noise.

So raw events live in the **event log**; only *distilled* output is promoted into the
vault — the daily rollup note, and any atomic notes you or the AI choose to write. This
is the [CODE method](https://fortelabs.com/blog/the-4-levels-of-personal-knowledge-management/):
**C**apture → **O**rganize → **D**istill → **E**xpress.

See [`VAULT-CONVENTIONS.md`](VAULT-CONVENTIONS.md) for the frontmatter schema and linking
rules that let the backend parse the vault deterministically.

## 2. The backend — a layered ingestion pipeline

Java 21 / Spring Boot 3, package root `com.secondbrain`. Each module is one stage of a
pipeline, and each stage is independently testable and re-runnable.

```
connector/   Connector interface + one impl per source (calendar, email, import, …)
ingest/      normalize raw items → canonical model, dedup, write event log + vault
domain/      canonical records: Event, Document, Entity
storage/     repositories (Postgres) + Markdown vault file access
enrichment/  AI: chunking, local embeddings, auto-tagging, entity extraction, summaries
index/       pgvector vector store + Postgres full-text + graph edges
api/         REST controllers: /search, /chat, /timeline, /graph
config/      Spring + Spring AI beans
```

- **`connector`** — a single `Connector` interface: `fetch(since)` returns a list of
  `SourceItem`s. Adding a new data source is a new class and nothing else (open/closed
  principle). Connectors are dumb pullers; they do no parsing.
- **`ingest`** — normalizes every source into one canonical model and deduplicates on a
  stable `sourceId`. Re-running a connector is therefore **idempotent** — safe to retry,
  safe to replay from scratch.
- **`enrichment`** — the AI stage. It runs *after* ingestion, so when a better embedding
  model appears you re-run enrichment alone, touching no connectors and re-fetching nothing.
- **`index`** — purely derived. Backed by Postgres so one local database serves relational
  data, full-text search, *and* vectors (via pgvector).

### Why a layered pipeline

The data goes through distinct transformations — fetch, normalize, enrich, index, serve.
Making each a separate stage means a change or failure in one (a flaky connector, a model
swap) is contained, and any stage can be re-run over existing data without redoing the
others. It also makes each stage trivially unit-testable in isolation.

## 3. The AI layer — private index, frontier answers

- **Embeddings run locally** via [Ollama](https://ollama.com/) (`nomic-embed-text`). The
  vector index is effectively a mathematical model of your entire life — it must never
  leave the machine. Local embedding keeps it private *and* free to rebuild.
- **Chat / RAG / summaries use the Claude API** (`claude-opus-4-7`). At query time, only
  the handful of chunks retrieved for *that specific question* are sent to the API — not
  the whole brain. You get frontier answer quality while exposure stays minimal and scoped.
- **[Spring AI](https://docs.spring.io/spring-ai/reference/)** is the glue: it provides one
  consistent API over the Ollama embedding model, the Anthropic chat model, and the
  pgvector store, so the enrichment and query code stays small.

## 4. Tech stack and the reason for each pick

| Layer        | Choice                                  | Why this and not the alternative |
|--------------|-----------------------------------------|-----------------------------------|
| Backend      | Java 21 + Spring Boot 3                 | Requested; mature scheduling, data, and web support |
| AI glue      | Spring AI                               | One API for Ollama + Anthropic + pgvector — less custom code |
| Embeddings   | Ollama `nomic-embed-text` (local)       | Index stays private and is free to regenerate |
| Chat / RAG   | Claude API (`claude-opus-4-7`)          | Best answer quality; only retrieved chunks are sent |
| Store + index| PostgreSQL + pgvector (local, Docker)   | One local DB = relational + full-text + vector; far fewer moving parts than a separate vector DB for a single-user app |
| Migrations   | Flyway                                  | Versioned, reproducible schema |
| Frontend     | React + Vite + TypeScript               | Lightweight SPA is enough for a single-user local tool; fast dev loop |
| Local infra  | Docker Compose                          | One command brings up the whole local stack |

## 5. Roadmap (what the scaffold deliberately leaves open)

The current repository is a **scaffold** — structure, architecture, domain model, and
infrastructure. Intentionally left as follow-up work:

1. Real `Connector` implementations (calendar, email, browser history, importers).
2. The enrichment pipeline: chunking, embedding calls, auto-tagging, entity extraction,
   daily-summary generation.
3. The `index` rebuild command and the RAG retrieval path.
4. Frontend views: timeline, daily-note editor, search, chat, graph.
