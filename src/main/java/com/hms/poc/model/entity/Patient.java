package com.hms.poc.model.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.hibernate.annotations.SQLDelete;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@ToString
@Table(schema = "patients")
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

