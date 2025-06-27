package com.hms.poc.repository.openehr;

import com.hms.poc.model.entity.EHRObservation;

import java.util.List;

public interface ObservationRepository {
    List<EHRObservation.EHRRecord> getObservations(Long archetypeId, Long ehrId);
}
