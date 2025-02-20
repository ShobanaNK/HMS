package com.hms.poc.repository;

import com.hms.poc.model.entity.PatientEhr;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.Optional;

public interface EhrRepository extends CrudRepository<PatientEhr, Long> {
    @Query("select * from ehr.patient_ehr where patient_id = :patientId")
    Optional<PatientEhr> findEhrByPatientId(Long patientId);
}
