package com.hms.poc.repository;

import com.hms.poc.model.entity.HMSEntity;
import com.hms.poc.model.entity.Patient;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.jdbc.core.RowMapper;
import org.springframework.stereotype.Component;
import org.springframework.stereotype.Repository;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

// TODO: Move the implementations, mapper, tableName to Impl class
@Repository
public interface PatientDBRepository extends HMSRepository {
    default void softDelete(Long id) {
        softDelete(TABLE_NAME, id);
    }

    default List<Patient> findAll(boolean includeDeleted) {
        // This might introduce performance issue - casst is unnecessary if we could directly implement here
        return findAll(ROW_MAPPER, TABLE_NAME, includeDeleted)
                .stream()
                .map(Patient.class::cast)
                .collect(Collectors.toList());
    }

    default Optional<? extends HMSEntity> findById(Long id) {
        return findById(ROW_MAPPER, TABLE_NAME, id);
    }

    default Optional<? extends HMSEntity> save(Patient patient) {
        if (patient != null && patient.getId() != null) {
            return update(ROW_MAPPER, TABLE_NAME, patient);
        } else if (patient != null) {
            return insert(ROW_MAPPER, TABLE_NAME, patient);
        }
        return Optional.empty();
    }

    RowMapper<Patient> ROW_MAPPER = new RowMapper<Patient>() {
            @Override
            public Patient mapRow(ResultSet rs, int rowNum) throws SQLException {
                Patient patient = new Patient();
                patient.setId(rs.getLong("id"));
                patient.setName(rs.getString("name"));
                patient.setDob(rs.getString("dob"));
                patient.setGender(rs.getString("gender"));
                patient.setAadhar_id(rs.getString("aadhar_id"));
                patient.setDeletedby(rs.getString("deletedby"));
                patient.setDeletedon(rs.getString("deletedon"));

                return patient;
            }
        };

    String TABLE_NAME = "patients.patient";
}//ListCrudRepository<Patient, Long>, HMSRepository {}