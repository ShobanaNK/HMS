package com.hms.poc.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Table(schema = "patients")
public record Patient(
        @Id
        Integer id,
    String name,
    String dob,
    String gender,
    String aadharId) {
}
