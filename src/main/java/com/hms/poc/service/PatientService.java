package com.hms.poc.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.hms.poc.model.Patient;
import com.hms.poc.repository.PatientRepository;

@Service
public class PatientService {

     private PatientRepository patientRepository;

     public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
     }

     public List<Patient> getPatients() {
            return patientRepository.getAllPatients();
     }
}
