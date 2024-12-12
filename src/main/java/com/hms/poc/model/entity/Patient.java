package com.hms.poc.model.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.relational.core.mapping.Table;

@Getter
@Setter
@ToString
@Table(schema = "patients")
public class Patient extends HMSEntity {
      private String name;
      private String dob;
      private String gender;
      private String aadharId;

      public Patient() {
            super();
      }

      // Used for assisting softDeletion
      public Patient(Long id) {
            this.id = id;
      }

      // Used in Tests
      public Patient(Long id, String name, String dob, String gender, String aadharId, String deletedby, String deletedon) {
            this.id = id;
            this.name = name;
            this.dob = dob;
            this.gender = gender;
            this.aadharId = aadharId;
            this.deletedby = deletedby;
            this.deletedon = deletedon;
      }
}

