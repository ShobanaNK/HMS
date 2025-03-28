package com.hms.poc.model;

import org.ehrbase.openehr.sdk.webtemplate.model.WebTemplateInputValue;
import org.ehrbase.openehr.sdk.webtemplate.model.WebTemplateValidation;

import java.util.List;

public record TemplateInput(
        String suffix,
        String type,
        String defaultValue,
        WebTemplateValidation validation,
        List<WebTemplateInputValue> list
) {
}
