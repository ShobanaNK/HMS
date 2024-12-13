package com.hms.poc.model.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Optional;

/*
@Getter
@Setter
@ToString*/
public record PatientDto(
        Optional<Long> id,
        String name,
        String dob,
        String gender,
        String aadharId,
        Optional<String> deletedDate
) {
    /*public PatientDto() {
        this(Optional.empty(), null, null, null, null, Optional.of(false));
    }*/
    /*public PatientDto {
        if (isDeleted.isEmpty()) isDeleted = Optional.of(false);
    }

    // Custom static factory method for default values
    public static PatientDto withDefaults() {
        return new PatientDto(
                Optional.empty(),
                null,
                null,
                null,
                null,
                Optional.empty()
        );
    }*/
}
/*
public class PatientDto {
    private Long id;
    private String name;
    private String dob;
    private String gender;
    private String aadharId;
    private Boolean isDeleted = false;


    public PatientDto() {
        super();
    }

    public PatientDto(Long id, String name, String dob, String gender, String aadharId, Boolean isDeleted) {
        this.id = id;
        this.name = name;
        this.dob = dob;
        this.gender = gender;
        this.aadharId = aadharId;
        this.isDeleted = isDeleted;
    }
}
*/


