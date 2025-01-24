package com.hms.poc.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.sql.Date;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.Period;
import java.time.format.DateTimeFormatter;

@Table(schema="patients", name="patient_insurance")
public record PatientInsurance(
        @Id
        Long id,
        Long patientId,
        String insuranceType,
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

    public String getEffectiveDateString() {
        LocalDate localDob = effectiveDate.toLocalDate();

        // Use DateTimeFormatter to format LocalDate as yyyy/MM/dd
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        return localDob.format(formatter);
    }

    public String getExpirationDateString() {
        LocalDate localDob = expirationDate.toLocalDate();

        // Use DateTimeFormatter to format LocalDate as yyyy/MM/dd
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        return localDob.format(formatter);
    }

    public Boolean getDeletedFlag() {
        return deletedOn != null;
    }
}
