# Vault conventions

Rules every Markdown file in `vault/` follows so the backend can parse it deterministically
and so the vault stays usable in Obsidian/Logseq.

## Frontmatter

Every note begins with a YAML frontmatter block:

```yaml
---
id: 20260520T0930-team-sync          # stable, unique, never reused
type: journal                        # journal | note | person | place | project | organization | resource
created: 2026-05-20T09:30:00+07:00   # ISO-8601 with timezone
updated: 2026-05-20T18:00:00+07:00
tags: [work, planning]
links: ["[[projects/s-brain]]", "[[people/alex]]"]   # outgoing wiki-links
---
```

- **`id`** is the primary key the index joins on. Once assigned it is never changed or
  reused, even if the file is renamed or moved.
- **`type`** decides which folder the file belongs in and how enrichment treats it.
- Timestamps are always ISO-8601 *with* timezone — a life log is meaningless without it.

## Linking

- Use `[[folder/slug]]` wiki-links to reference other notes and entities.
- A link to a non-existent entity is allowed — it signals the indexer to create a stub
  entity note. This is how the knowledge graph grows organically.
- Links are bidirectional: the backend computes backlinks; do not maintain them by hand.

## Naming

| Type         | Location              | Filename |
|--------------|-----------------------|----------|
| Daily note   | `10-journal/<year>/`  | `YYYY-MM-DD.md` |
| Atomic note  | `20-notes/`           | `kebab-case-title.md` |
| Person       | `30-entities/people/` | `firstname-lastname.md` |
| Project      | `30-entities/projects/` | `kebab-case-name.md` |
| Resource     | `40-resources/`       | `kebab-case-title.md` |

## Lifecycle

1. New automated captures and imports land in `00-inbox/`.
2. Triage promotes them: notable items become atomic notes in `20-notes/` or get folded
   into the day's journal note; reference material moves to `40-resources/`.
3. Completed projects and stale notes move to `90-archive/` — kept for history, excluded
   from active views.
