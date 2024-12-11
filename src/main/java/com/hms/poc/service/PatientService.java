package com.hms.poc.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.hms.poc.model.dto.PatientDto;
import com.hms.poc.model.entity.HMSEntity;
import com.hms.poc.repository.PatientDBRepository;
import com.hms.poc.service.mapper.PatientEntityMapper;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.hms.poc.model.entity.Patient;

@Service
public class PatientService {

     private final PatientDBRepository patientRepository;
     private final Logger logger = LoggerFactory.getLogger(PatientService.class);
     private final PatientEntityMapper mapper;

     @Autowired
     public PatientService(PatientDBRepository patientRepository, PatientEntityMapper mapper) {
         this.patientRepository = patientRepository;
         this.mapper = mapper;
     }

    /**
     * getPatients
     *
     * Returns all patients associated with the user.
     *
     * @return List of patients
     */
     public List<PatientDto> getPatients() {
        // List<Patient> patients = patientRepository.findAll();
         List<PatientDto> patientDtos = new ArrayList<PatientDto>();

         List<Patient> patients = patientRepository.findAllPatients(true);
         mapper.mapPatientListToPatientDtoList(patients, patientDtos);
         return patientDtos;
     }

    /**
     * getPatientById
     *  Gets the patient details for the given ID
     * @param id - patient id
     * @return Patient
     */
     public PatientDto getPatientById(Long id) {
          Optional<? extends HMSEntity> patient = patientRepository.findPatientById(id);

          if (patient.isPresent()) {
              PatientDto patientDto = new PatientDto();
              mapper.mapPatientToPatientDto((Patient) patient.get(), patientDto);
              return patientDto;
          }
          return null;
     }

    /**
     * Creates a new patient.
     * @param patientDto
     * @return Updated Patient object
     */
     public PatientDto createPatient(PatientDto patientDto) {
         logger.info(patientDto.toString());

         Patient newPatient = new Patient();
         // maps dto to entity, fields are mapped as defined in mapper.
         mapper.mapPatientDtoToPatient(patientDto, newPatient);
         logger.info("New Patient data for insert " + newPatient.toString());
         logger.info("INput patient data " + patientDto.toString());

         // add patient
         Optional<? extends HMSEntity> OptionalHMSEntity = patientRepository.addPatient(newPatient);

         // convert entity to DTO.
         if (OptionalHMSEntity.isPresent()) {
             PatientDto newPatientDto = new PatientDto();
             mapper.mapPatientToPatientDto((Patient) OptionalHMSEntity.get(), newPatientDto);
             return newPatientDto;
         }

         return null;

     }

    /**
     * updatePatient
     *
     * Updates patient
     * @param patient - PatientDTO
     * @return - Updated Patient object
     *
     *  only the fields with not-null values will be updated.
     *  update need not pass in all the fields in request.
     *  deleted patients cannot be updated.
     */
     public PatientDto updatePatient(PatientDto patient) {
         /*  only the fields with not-null values will be updated.
             update need not pass in all the fields in request */
         logger.info(patient.toString());

         // Update only if the patient exists and is not deleted already.
         if (patient != null && patient.getId() != null) {
             Optional<? extends HMSEntity> OptionalHMSEntity = patientRepository.findPatientById(patient.getId());
             if (OptionalHMSEntity.isPresent()) {
                 Patient dbPatient = (Patient) OptionalHMSEntity.get();
                 logger.info(" DB patient ==> " + dbPatient.toString());
                 if(dbPatient.getDeletedon() != null) {
                     throw new OperationNotPermitted("Patient is marked deleted. Cannot update deleted patient.");
                 }
             } else {
                 throw new OperationNotPermitted("Patient does not exist.");
             }
         }

         Patient newPatient = new Patient();
         // maps dto to entity, fields are mapped as defined in mapper.
         mapper.mapPatientDtoToPatient(patient, newPatient);
         logger.info("New Patient data for insert of update " + newPatient.toString());
         logger.info("INput patient data " + patient.toString());

         // convert entity to DTO.
         Optional<? extends HMSEntity> OptionalHMSEntity = patientRepository.updatePatient(newPatient);
         if (OptionalHMSEntity.isPresent()) {
             PatientDto patientDto = new PatientDto();
             mapper.mapPatientToPatientDto((Patient) OptionalHMSEntity.get(), patientDto);
             return patientDto;
         }

         return null;
     }

    /**
     * deletePatient
     * Soft deletes a patient by setting deleted field to current date.
     * @param id - patient ID
     */
     public void deletePatient(Long id) {
        patientRepository.softDeletePatient(id);
     }
}
