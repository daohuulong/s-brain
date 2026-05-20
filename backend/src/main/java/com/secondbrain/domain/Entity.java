package com.secondbrain.domain;

/**
 * A graph anchor — a person, place, project, or organization that events and
 * documents link to. Entities are the join points that connect distant days.
 *
 * @param id   stable id, e.g. {@code "person-alex-tran"}
 * @param type the kind of anchor
 * @param name display name
 * @param path path to the entity's Markdown file in the vault, if one exists
 */
public record Entity(
        String id,
        EntityType type,
        String name,
        String path) {

    public enum EntityType { PERSON, PLACE, PROJECT, ORGANIZATION }
}
