package com.hms.poc.model.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table(schema = "ehr")
public record PatientEhr(
        @Id
        Long id,
        Long patientId
) { }
