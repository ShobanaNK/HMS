package com.hms.poc.repository;

import com.hms.poc.model.PatientProjection;
import com.hms.poc.model.entity.Patient;

import java.util.List;

public interface CustomPatientRepo {
    List<Patient> findAllActivePatients();
    List<PatientProjection> findPatients(int offset, int limit, Boolean includeDeleted, String namePattern, String gender, String aadharIdPattern);
    Integer getPatientsCount(Boolean includeDeleted, String namePattern, String gender, String aadharIdPattern);
    int softDelete(Long id);
    boolean isActive(Long id);
}
