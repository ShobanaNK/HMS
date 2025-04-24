package com.hms.poc.model.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

@Table(schema = "ehr")
public record TemplateStore (
        @Id
        Long id,
        String templateId,
        String archetypeId,
        OffsetDateTime createdOn,
        String createdBy,
        OffsetDateTime deletedOn,
        String deletedBy
)
{
    public TemplateStore(String templateId, String archetypeId) {
        this(null, templateId, archetypeId, OffsetDateTime.now(), "TEST_CREATOR", null, null);
    }
}
