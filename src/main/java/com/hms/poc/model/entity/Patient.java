package com.hms.poc.model.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.context.annotation.Scope;
import org.springframework.data.annotation.Transient;
import org.springframework.data.relational.core.mapping.Table;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;

import java.sql.ResultSet;
import java.sql.SQLException;

@Getter
@Setter
@ToString
@Component
@Scope("prototype")
//@Table(schema = "patients")
//@Where(clause = "deletedon is null")
public class Patient extends HMSEntity {
      private String name;
      private String dob;
      private String gender;
      private String aadhar_id;

      public Patient() {
            super();
      }

      /*// Used for assisting softDeletion
      public Patient(Long id) {
            this.id = id;
      }*/

      // Used in Tests
      public Patient(Long id, String name, String dob, String gender, String aadharId, String deletedby, String deletedon) {
            //super(deletedby, deletedon, "patients.patient", "Patient");
            this.id = id;
            this.name = name;
            this.dob = dob;
            this.gender = gender;
            this.aadhar_id = aadharId;
            this.deletedby = deletedby;
            this.deletedon = deletedon;
      }
/*
     // @Transient
      public static RowMapper<Patient> rowmapper = new RowMapper<Patient>() {
            @Override
            public Patient mapRow(ResultSet rs, int rowNum) throws SQLException {
                  Patient patient = new Patient();
                  patient.setId(rs.getLong("id"));
                  patient.setName(rs.getString("name"));
                  patient.setDob(rs.getString("dob"));
                  patient.setGender(rs.getString("gender"));
                  patient.setAadharId(rs.getString("aadhar_id"));
                  patient.setDeletedby(rs.getString("deletedby"));
                  patient.setDeletedon(rs.getString("deletedon"));

                  return patient;
            }
      };
*/

}

