CREATE EXTENSION IF NOT EXISTS vector;

-- SOURCE OF TRUTH: the raw, normalized timeline. Append-only.
CREATE TABLE event (
    id          TEXT PRIMARY KEY,          -- "<source>:<externalId>", stable across re-fetches
    source      TEXT        NOT NULL,
    occurred_at TIMESTAMPTZ NOT NULL,
    kind        TEXT        NOT NULL,
    title       TEXT,
    body        TEXT,
    ingested_at TIMESTAMPTZ NOT NULL DEFAULT now()
);
CREATE INDEX idx_event_occurred_at ON event (occurred_at);
CREATE INDEX idx_event_source      ON event (source);

-- Graph anchors: people, places, projects, organizations.
CREATE TABLE entity (
    id   TEXT PRIMARY KEY,
    type TEXT NOT NULL,
    name TEXT NOT NULL,
    path TEXT                              -- vault file, if the entity has a note
);

-- Which events / documents touch which entities (the graph edges).
CREATE TABLE entity_ref (
    ref_id    TEXT NOT NULL,               -- event.id or document.id
    entity_id TEXT NOT NULL REFERENCES entity (id),
    PRIMARY KEY (ref_id, entity_id)
);

-- DERIVED: index of vault Markdown documents. Fully rebuildable from the vault.
CREATE TABLE document (
    id      TEXT PRIMARY KEY,              -- frontmatter `id`
    type    TEXT NOT NULL,
    path    TEXT NOT NULL,
    created TIMESTAMPTZ,
    updated TIMESTAMPTZ,
    content TEXT,
    content_fts tsvector
        GENERATED ALWAYS AS (to_tsvector('english', coalesce(content, ''))) STORED
);
CREATE INDEX idx_document_fts ON document USING GIN (content_fts);

-- The pgvector embedding table (`vector_store`) is created and owned by Spring AI
-- when `spring.ai.vectorstore.pgvector.initialize-schema=true`.
