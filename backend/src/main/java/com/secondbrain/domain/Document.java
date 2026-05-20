package com.secondbrain.domain;

import java.time.Instant;
import java.util.List;

/**
 * A Markdown file from the vault, parsed into structured form. The vault is the
 * source of truth for curated knowledge; this is its in-memory representation.
 *
 * @param id      the frontmatter {@code id}
 * @param type    journal | note | person | place | project | organization | resource
 * @param path    path relative to the vault root
 * @param created creation timestamp from frontmatter
 * @param updated last-updated timestamp from frontmatter
 * @param tags    frontmatter tags
 * @param links   outgoing wiki-links to other documents / entities
 * @param content Markdown body, frontmatter stripped
 */
public record Document(
        String id,
        String type,
        String path,
        Instant created,
        Instant updated,
        List<String> tags,
        List<String> links,
        String content) {
}
