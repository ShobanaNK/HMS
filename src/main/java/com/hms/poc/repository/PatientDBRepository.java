package com.hms.poc.repository;

import com.hms.poc.model.entity.Patient;
import org.springframework.data.repository.ListCrudRepository;

public interface PatientDBRepository extends ListCrudRepository<Patient, Long>, CustomPatientRepo {

}