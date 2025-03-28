package com.hms.poc.model;

import java.util.List;

public record TemplateElement(
        String path,
        //Boolean inContext,
        //String rmtype,
        String name,
        //Integer mincount,
        //Integer maxcount,
        List<TemplateInput> inputs
) {
    public void addInput(TemplateInput templateInput) {
        this.inputs.add(templateInput);
    }
}
