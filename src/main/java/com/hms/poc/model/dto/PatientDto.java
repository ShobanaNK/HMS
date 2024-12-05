package com.hms.poc.model.dto;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.util.Date;
@Getter
@Setter
@ToString
public class PatientDto {
    private Integer id;
    private String name;
    private String dob;
    private String gender;
    private String aadharId;
    private String deleted;

    public PatientDto() {
        super();
    }

    public PatientDto(Integer id, String name, String dob, String gender, String aadharId, String deleted) {
        this.id = id;
        this.name = name;
        this.dob = dob;
        this.gender = gender;
        this.aadharId = aadharId;
        this.deleted = deleted;
    }
}

