package com.hms.poc.repository;

import com.hms.poc.model.PatientInsurance;
import org.springframework.data.repository.ListCrudRepository;

public interface PatientInsuranceDBRepository extends ListCrudRepository<PatientInsurance, Long>, CustomPatientInsuranceRepo {
}
