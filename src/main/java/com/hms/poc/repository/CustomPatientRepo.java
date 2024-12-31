package com.hms.poc.repository;

import com.hms.poc.model.entity.Patient;

import java.util.List;

public interface CustomPatientRepo {
    List<Patient> findAllActivePatients();
    int softDelete(Long id);
}
