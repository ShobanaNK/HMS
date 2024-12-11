package com.hms.poc.model.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.context.annotation.Scope;
import org.springframework.stereotype.Component;

@Getter
@Setter
@ToString
@Component
@Scope("prototype")
public class Patient extends HMSEntity {
      private String name;
      private String dob;
      private String gender;
      private String aadhar_id;

      public Patient() {
            super();
      }

      // Used in Tests
      public Patient(Long id, String name, String dob, String gender, String aadharId, String deletedby, String deletedon) {
            this.id = id;
            this.name = name;
            this.dob = dob;
            this.gender = gender;
            this.aadhar_id = aadharId;
            this.deletedby = deletedby;
            this.deletedon = deletedon;
      }
}

