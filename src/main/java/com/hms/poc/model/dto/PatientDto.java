package com.hms.poc.model.dto;

import java.util.Optional;

public record PatientDto(
        Optional<Long> id, // Optional to represent possible null id for add
        String name,
        String dob,
        String gender,
        String aadharId,
        String deletedByName,
        Optional<String> deletedDate
) { }


