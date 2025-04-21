package com.hms.poc.model;

import org.springframework.data.relational.core.mapping.Table;

import java.util.List;

@Table(schema = "ehr")
public record TemplateElement(
        String path,
        String name,
        String archetypeId,
        List<TemplateInput> inputs
) {
    public void addInput(TemplateInput templateInput) {
        this.inputs.add(templateInput);
    }
}
