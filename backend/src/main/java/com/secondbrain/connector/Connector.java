package com.secondbrain.connector;

import java.time.Instant;
import java.util.List;

/**
 * A pluggable source of life data — one implementation per external source
 * (calendar, email, browser history, an import file, …).
 *
 * <p>Connectors only <em>pull</em> raw data. Normalization, deduplication, and
 * persistence all happen in the ingest layer, so adding a source never touches
 * the core pipeline — it is just a new class implementing this interface.
 */
public interface Connector {

    /** Stable identifier for this source, e.g. {@code "google-calendar"}. */
    String sourceId();

    /** Pull every item created or changed at or after {@code since}. */
    List<SourceItem> fetch(Instant since);
}
