package com.secondbrain.connector;

import java.time.Instant;
import java.util.Map;

/**
 * A raw, un-normalized item as returned by a {@link Connector}.
 *
 * @param externalId id unique within the source; the ingest layer deduplicates on it
 *                   so re-fetching the same window is idempotent
 * @param occurredAt when the underlying thing actually happened
 * @param kind       source-specific type, e.g. {@code "calendar.event"}, {@code "email.message"}
 * @param payload    raw fields, normalized later by the ingest layer
 */
public record SourceItem(
        String externalId,
        Instant occurredAt,
        String kind,
        Map<String, Object> payload) {
}
