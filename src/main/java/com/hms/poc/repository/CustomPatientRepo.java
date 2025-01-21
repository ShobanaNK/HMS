package com.hms.poc.repository;

import com.hms.poc.model.PatientProjection;

import java.util.List;

public interface CustomPatientRepo {
    List<PatientProjection> findPatients(Boolean includeDeleted, String namePattern, String gender, String aadharIdPattern);
    int softDelete(Long id);
}
