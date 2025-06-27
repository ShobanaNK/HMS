package com.hms.poc.model.entity;

import java.util.Date;
import java.util.List;

public record EHRObservation(
        Long archetypeId,
        String archetypeName,
        List<EHRRecord> records
        ) {
    public record EHRRecord(
            Date recordedDate,
            String value,
            String unit
    ) { }
}
