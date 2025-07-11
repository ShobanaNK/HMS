package com.hms.poc.repository.openehr;

import com.hms.poc.model.entity.PatientEhr;
import org.springframework.data.jdbc.repository.query.Query;
import org.springframework.data.repository.CrudRepository;

import java.util.List;

public interface EhrRepository extends CrudRepository<PatientEhr, Long>, ObservationRepository {
    @Query("select * from ehr.patient_ehr where patient_id = :patientId")
    List<PatientEhr> listEhrByPatientId(Long patientId);
}
