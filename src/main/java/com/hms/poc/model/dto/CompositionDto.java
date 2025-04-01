package com.hms.poc.model.dto;

import com.nedap.archie.rm.composition.Composition;

public record CompositionDto(
    String templateId,
    Composition composition
){}
