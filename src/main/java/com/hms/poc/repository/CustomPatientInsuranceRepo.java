package com.hms.poc.repository;

import com.hms.poc.model.PatientInsurance;

import java.util.List;

public interface CustomPatientInsuranceRepo {
    List<PatientInsurance> findAllInsurancesForPatient(Long patientId, Boolean includeDeleted);
    int softDelete(Long id);
}
