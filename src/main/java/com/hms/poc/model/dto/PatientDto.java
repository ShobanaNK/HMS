package com.hms.poc.model.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

@Getter
@Setter
@ToString
public class PatientDto {
    private Long id;
    private String name;
    private String dob;
    private String gender;
    private String aadhar_id;
    private Boolean isDeleted = false;


    public PatientDto() {
        super();
    }

    public PatientDto(Long id, String name, String dob, String gender, String aadharId, Boolean isDeleted) {
        this.id = id;
        this.name = name;
        this.dob = dob;
        this.gender = gender;
        this.aadhar_id = aadharId;
        this.isDeleted = isDeleted;
    }
}

