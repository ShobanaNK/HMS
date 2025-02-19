package com.hms.poc.model.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

@Table(schema = "patients")
public record TemplateStore (
        @Id
        Long id,
        String templateId,
        String content,
        OffsetDateTime createdOn,
        String createdBy
)
{
    public TemplateStore(String templateId, String content) {
        this(null, templateId, content, OffsetDateTime.now(), "TEST_CREATOR");
    }
}
