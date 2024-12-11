package com.hms.poc.repository.implementation;

import com.hms.poc.model.entity.HMSEntity;
import com.hms.poc.model.entity.Patient;
import com.hms.poc.repository.PatientDBRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Repository
public class PatientDBRepositoryImpl extends HMSRepositoryImpl implements PatientDBRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public PatientDBRepositoryImpl(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate);
        this.jdbcTemplate = jdbcTemplate;
    }

    public void softDeletePatient(Long id) {
        softDelete(TABLE_NAME, id);
    }

    public List<Patient> findAllPatients(boolean includeDeleted) {
        // This might introduce performance issue - casst is unnecessary if we could directly implement here
        return findAll(ROW_MAPPER, TABLE_NAME, includeDeleted)
                .stream()
                .map(Patient.class::cast)
                .collect(Collectors.toList());
    }

    public Optional<? extends HMSEntity> findPatientById(Long id) {
        return findById(ROW_MAPPER, TABLE_NAME, id);
    }

    /**
     * updates Patient. Fields with null values will not be updated in case of update.
     * @param patient
     * @return
     */
    public Optional<? extends HMSEntity> updatePatient(Patient patient) {
        if (patient != null && patient.getId() != null) {
            return update(ROW_MAPPER, TABLE_NAME,
                    buildUpdateParams(patient, TABLE_COLUMNS),
                    patient.getId());
        }
        return Optional.empty();
    }

    /**
     * addPatient - Adds patient to db.
     * @param patient
     * @return
     */
    public Optional<? extends HMSEntity> addPatient(Patient patient) {
        if (patient != null) {
            return insert(ROW_MAPPER, TABLE_NAME,
                        buildInsertParams(patient, TABLE_COLUMNS));
        }
        return Optional.empty();
    }
}