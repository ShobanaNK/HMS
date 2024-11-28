package com.hms.poc.service;

import java.util.List;

import com.hms.poc.repository.PatientDBRepository;
import org.springframework.stereotype.Service;

import com.hms.poc.model.Patient;

@Service
public class PatientService {

     private final PatientDBRepository patientRepository;

     public PatientService(PatientDBRepository patientRepository) {
        this.patientRepository = patientRepository;
     }

     public List<Patient> getPatients() {
            return patientRepository.findAll();
     }
}
