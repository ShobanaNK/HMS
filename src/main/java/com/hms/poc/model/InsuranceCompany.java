package com.hms.poc.model;


import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.time.OffsetDateTime;
import java.util.Optional;

@Table(schema = "patients", name = "insurance_company")
public record InsuranceCompany(
        @Id
        Long id,
        String name,
        String lastUpdatedBy,
        OffsetDateTime lastUpdatedOn
) {
    public InsuranceCompany(String name) {
        this(null, name,"TEST_CREATOR", null);
    }

    public InsuranceCompany(Long id, String name) {
        this(id, name,"TEST_CREATOR", null);
    }
}
