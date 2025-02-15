package com.hms.poc.repository.openehr;

import com.nedap.archie.rm.composition.Composition;
import jakarta.annotation.Nullable;

import java.util.UUID;

public interface CompositionRepository {
    public void commit(UUID ehrId, Composition composition, @Nullable UUID contributionId, @Nullable UUID auditId);
}
