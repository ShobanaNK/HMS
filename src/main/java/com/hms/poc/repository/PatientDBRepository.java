package com.hms.poc.repository;

import com.hms.poc.model.entity.HMSEntity;
import com.hms.poc.model.entity.Patient;
import org.springframework.jdbc.core.RowMapper;

import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PatientDBRepository extends HMSRepository {
    void softDeletePatient(Long id);
    List<Patient> findAllPatients(boolean includeDeleted);
    Optional<? extends HMSEntity> findPatientById(Long id);
    public Optional<? extends HMSEntity> addPatient(Patient patient);
    public Optional<? extends HMSEntity> updatePatient(Patient patient);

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

    // Name of all the table columns. The entities should have the fields named exactly the same.
    // excluding id, deletedby, deletedon.
    List<String> TABLE_COLUMNS = List.of(
                                    "name",
                                    "dob",
                                    "gender",
                                    "aadhar_id"
    );

    String TABLE_NAME = "patients.patient";
}//ListCrudRepository<Patient, Long>, HMSRepository {}