package com.hms.poc.repository.openehr;

import com.nedap.archie.rm.composition.Composition;

public interface CompositionRepository {
    public void commit(Long ehrId, Composition composition);
}
