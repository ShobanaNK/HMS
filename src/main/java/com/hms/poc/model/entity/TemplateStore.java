package com.hms.poc.model.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

@Table(schema = "ehr")
public record TemplateStore (
        @Id
        Long id,
        String templateId,
        String content,
        OffsetDateTime createdOn,
        String createdBy,
        OffsetDateTime deletedOn,
        String deletedBy
)
{
    public TemplateStore(String templateId, String content) {
        this(null, templateId, content, OffsetDateTime.now(), "TEST_CREATOR", null, null);
    }
}
