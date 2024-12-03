package com.hms.poc.service;

import java.util.List;
import java.util.Optional;

import com.hms.poc.repository.PatientDBRepository;
import org.springframework.stereotype.Service;

import com.hms.poc.model.Patient;

@Service
public class PatientService {

     private final PatientDBRepository patientRepository;

     public PatientService(PatientDBRepository patientRepository) {
         this.patientRepository = patientRepository;
     }

    /**
     * getPatients
     *
     * Returns all patients associated with the user.
     *
     * @return List of patients
     */
     public List<Patient> getPatients() {
         return patientRepository.findAll();
     }

    /**
     * getPatientById
     *  Gets the patient details for the given ID
     * @param id - patient id
     * @return Patient
     */
     public Patient getPatientById(int id) {
          Optional<Patient> patient = patientRepository.findById(id);
          return patient.orElse(null);
     }

    /**
     * addOrUpdatePatient
     *
     * Updates patient if id exists else adds new
     * @param patient - Patient
     * @return - Updated Patient object
     */
     public Patient addOrUpdatePatient(Patient patient) {
         return patientRepository.save(patient);
     }

    /**
     * deletePatient
     * Soft deletes a patient by setting deleted field to current date.
     * @param id - patient ID
     */
     public void deletePatient(int id) {
        patientRepository.deleteById(id);
     }



}
