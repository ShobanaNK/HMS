package com.hms.poc.model.entity;

import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.springframework.data.annotation.Id;
import org.springframework.data.relational.core.mapping.Table;

import java.util.Optional;


// Patient as a record
@Table(schema = "patients")
public record Patient(
        @Id
        Long id,
        String name,
        String dob,
        String gender,
        String aadharId,
        String deletedBy,
        String deletedOn
) {
      /*public Patient {
            this(
                    id,
                    name,
                    dob,
                    gender,
                    aadharId,
                    Optional.ofNullable(deletedBy),
                    Optional.ofNullable(deletedOn)
            );
      }

      // Custom static factory method for default values
      public static Patient withDefaults() {
            return new Patient(
                    null,
                    null,
                    null,
                    null,
                    null,
                    null,
                    null
            );
      }*/
      /*public Patient() {
            this(null, null, null, null, null, null, null);
      }*/
}
/*
      public Patient(Long id, String name, String dob, String gender, String aadharId, String deletedBy, String deletedOn) {
            this(
                    id,
                    name,
                    dob,
                    gender,
                    aadharId,
                    Optional.ofNullable(deletedBy),
                    Optional.ofNullable(deletedOn)
            );
      }
}
/*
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
*/


