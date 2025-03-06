package com.hms.poc.model.entity;

import com.fasterxml.jackson.databind.JsonNode;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;

@Table(schema = "patients", name = "patient_document")
public record PatientDocument(
     Long id,
     Long patientId,
     Long documentCategory,
     String documentLocation,
     JsonNode documentMetadata,
     String createdBy,
     OffsetDateTime createdOn,
     String deletedBy,
     OffsetDateTime deletedOn
){ }
