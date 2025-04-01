package com.hms.poc.repository.openehr;

import com.nedap.archie.rm.composition.Composition;

import java.util.Optional;

public interface CompositionRepository {
    public Optional<Long> commit(Long ehrId, Composition composition);
    public String read(Long compId);
    public String getTemplateId(Long compId);
}
