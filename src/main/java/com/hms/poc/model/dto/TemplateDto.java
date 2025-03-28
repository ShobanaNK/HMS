package com.hms.poc.model.dto;

import com.hms.poc.model.TemplateElement;

import java.util.List;

public record TemplateDto (
    String templateId,
    List<TemplateElement> templateElements
){

    public void addElement(TemplateElement templateElement) {
        this.templateElements.add(templateElement);
    }
}
