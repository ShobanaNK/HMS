package com.hms.poc.model.entity;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.sql.Date;
import java.time.OffsetDateTime;

// Patient as a record
@Table(schema = "patients")
public record Patient(
        @Id
        Long id,
        String name,
        Date dob,
        String gender,
        String aadharId,
        String deletedBy,
        OffsetDateTime deletedOn
) { }

