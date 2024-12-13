package com.hms.poc.model.entity;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

// Patient as a record
@Table(schema = "patients")
public record Patient(
        @Id
        Long id,
        String name,
        String dob,
        String gender,
        String aadharId,
        String deletedBy,
        String deletedOn
) { }

