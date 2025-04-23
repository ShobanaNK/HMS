package com.hms.poc.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table(schema="ehr", name="archetype_inputs")
public record TemplateInput(
        @Id
        Long Id,
        Long archetypeIdentifier,
        String suffix,
        String type,
        String defaultValue,
        String validation, // JSON string
        String list // JSON string
) {
}
