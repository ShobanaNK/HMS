package com.hms.poc.model;

import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.SQLDelete;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Date;

@Table(schema = "patients")
@SQLDelete(sql = "UPDATE patients.patient SET deleted = '12/12/2024' WHERE id=?")
//@FilterDef(name = "deletedPatientFilter")
//@Filter(name = "deletedPatientFilter", condition = "deleted is null")
public record Patient(
        @Id
        //@GeneratedValue(strategy = GenerationType.IDENTITY)
      Integer id,
      String name,
      String dob,
      String gender,
      String aadharId,
                      String deleted) {
}

