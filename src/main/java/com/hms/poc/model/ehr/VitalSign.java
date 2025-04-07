package com.hms.poc.model.ehr;

import java.time.OffsetDateTime;

public record VitalSign(
        Long Id, //compositionId
        Double temperature, // Celsius
        Integer systolic, //mm[Hg]
        Integer diastolic, // mm[Hg]
        Double bodyMassIndex, // kg/m2
        Double height, //cm
        Double weight, //kg
        Integer pulseRate, //\min
        Integer oxygenSaturation, // %
        Integer respiratorRate, //\min
        OffsetDateTime recordedTime // In IST
) {
}
