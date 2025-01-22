package com.hms.poc.repository;

import com.hms.poc.model.PatientProjection;
import com.hms.poc.model.entity.Patient;

import java.util.List;

public interface CustomPatientRepo {
    List<Patient> findAllActivePatients();
    List<PatientProjection> findPatients(Boolean includeDeleted, String namePattern, String gender, String aadharIdPattern);
    int softDelete(Long id);
}
