package com.hms.poc.model;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.Filter;
import org.hibernate.annotations.FilterDef;
import org.hibernate.annotations.SQLDelete;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Date;
@Getter
@Setter
@ToString
@Table(schema = "patients")
@SQLDelete(sql = "UPDATE patients.patient SET deleted = '12/12/2024' WHERE id=?")
public class Patient {
      @Id
      private Integer id;
      private String name;
      private String dob;
      private String gender;
      private String aadharId;
      private String deleted;

      public Patient() {
            super();
      }

      public Patient(Integer id, String name, String dob, String gender, String aadharId, String deleted) {
            this.id = id;
            this.name = name;
            this.dob = dob;
            this.gender = gender;
            this.aadharId = aadharId;
            this.deleted = deleted;
      }
}
/*//@FilterDef(name = "deletedPatientFilter")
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
      public static Patient withDefaults() {
            return new Patient(null, null, null, null, null, null);
      }
}*/

