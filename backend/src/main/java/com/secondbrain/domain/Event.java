package com.secondbrain.domain;

import java.time.Instant;
import java.util.List;

/**
 * A normalized entry in the raw timeline — the canonical form of one thing that
 * happened. Stored append-only in the event log, which is a source of truth.
 *
 * @param id         stable internal id, {@code "<source>:<externalId>"}
 * @param source     which connector produced it
 * @param occurredAt when it happened
 * @param kind       normalized type, e.g. {@code "meeting"}, {@code "email"}, {@code "visit"}
 * @param title      short human-readable label
 * @param body       full text content, if any
 * @param entityRefs ids of entities (people / places / projects) this event touches
 */
public record Event(
        String id,
        String source,
        Instant occurredAt,
        String kind,
        String title,
        String body,
        List<String> entityRefs) {
}
