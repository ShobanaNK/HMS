package com.hms.poc.model.dto;

import java.time.LocalDate;
import java.time.Period;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

public record PatientDto(
        Optional<Long> id, // Optional to represent possible null id for add
        String name,
        String dob,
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
        String createdByName,
        String createdDate,
        String lastUpdatedByName,
        String lastUpdatedByDate,
        String deletedByName,
        Optional<String> deletedDate
) {
    public String getAgeString() {
        if (dob == null) {
            return "DOB unknown";
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        Period period = Period.between(LocalDate.parse(dob, formatter), LocalDate.now());
        int years = period.getYears();
        int months = period.getMonths();

        return years + " years " + (months > 0 ? months + " months" : "");
    }

    public Boolean getDeletedFlag() {
        return deletedDate.isPresent()? true: false;
    }

    public Long getId() {
        return id.isPresent()? id.get() : 0;
    }
}


