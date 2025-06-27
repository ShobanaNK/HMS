package com.hms.poc.repository.openehr.implementation;

import com.hms.poc.model.entity.EHRObservation;
import com.hms.poc.repository.openehr.ObservationRepository;

import java.util.List;

public class ObservationRepositoryImpl implements ObservationRepository {
    @Override
    public List<EHRObservation.EHRRecord> getObservations(Long archetypeId, Long ehrId) {
        return List.of();
    }
}
