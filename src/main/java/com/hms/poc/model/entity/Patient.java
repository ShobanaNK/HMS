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
        String address,
        String location,
        String aadharId,
        String abhaId,
        String phoneNumber,
        String emailId,
        String emergencyContactName,
        String emergencyRelation,
        String emergencyContactNumber,
        String emergencyEmailId,
        String createdBy,
        OffsetDateTime createdOn,
        String lastUpdatedBy,
        OffsetDateTime lastUpdatedOn,
        String deletedBy,
        OffsetDateTime deletedOn
) { }

