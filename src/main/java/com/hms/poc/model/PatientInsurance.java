package com.hms.poc.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.sql.Date;
import java.time.OffsetDateTime;

@Table(schema="patients", name="patient_insurance")
public record PatientInsurance(
        @Id
        Long id,
        Long patientId,
        Integer insuranceType,
        Long insuranceCompanyId,
        String policyNumber,
        String groupNumber,
        String subscriberId,
        Date effectiveDate,
        Date expirationDate,
        OffsetDateTime lastUpdatedOn,
        String lastUpdatedBy,
        OffsetDateTime deletedOn,
        String deletedBy
        ) {

    public PatientInsurance withUpdatedDetails() {
        return new PatientInsurance(this.id,
                this.patientId,
                this.insuranceType,
                this.insuranceCompanyId,
                this.policyNumber,
                this.groupNumber,
                this.subscriberId,
                this.effectiveDate,
                this.expirationDate,
                OffsetDateTime.now(),
                "TEST_CREATOR",
                this.deletedOn,
                this.deletedBy);
    }
}
