package com.hms.poc.model;

import java.sql.Date;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.Period;

/**
 * Projection for generating patient list with minimal fields.
 * @param id
 * @param name
 * @param dob
 * @param gender
 * @param aadharId
 * @param deletedOn
 */
public record PatientProjection (
    Long id,
    String name,
    Date dob,
    String gender,
    String aadharId,
    String location,
    OffsetDateTime deletedOn
) {
    public String getAgeString() {
        if (dob == null) {
            return "DOB unknown";
        }
        Period period = Period.between(dob.toLocalDate(), LocalDate.now());
        int years = period.getYears();
        int months = period.getMonths();

        return years + " years " + (months > 0 ? months + " months" : "");
    }

    public Boolean getDeletedFlag() {
        return deletedOn != null;
    }
}
