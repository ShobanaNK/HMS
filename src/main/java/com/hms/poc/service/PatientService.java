package com.hms.poc.service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.hms.poc.model.dto.PatientDto;
import com.hms.poc.repository.PatientDBRepository;
import com.hms.poc.service.mapper.PatientEntityMapper;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import com.hms.poc.model.entity.Patient;

@Service
public class PatientService {

     private final PatientDBRepository patientRepository;
     private final Logger logger = LoggerFactory.getLogger(PatientService.class);
     private final PatientEntityMapper mapper;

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
     public List<PatientDto> getPatients(Boolean includeDeleted) {
         List<Patient> patients;
         if (includeDeleted) {
             patients = patientRepository.findAll();
         } else {
             patients = patientRepository.findAllActivePatients();
         }
         List<PatientDto> patientDtos = new ArrayList<PatientDto>();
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
          Optional<Patient> patient = patientRepository.findById(id);
          PatientDto patientDto = new PatientDto();
          if (patient.isPresent()) {
              mapper.mapPatientToPatientDto(patient.get(), patientDto);
              return patientDto;
          }
          return null;
     }

    /**
     * addOrUpdatePatient
     *
     * Updates patient if id exists else adds new
     * @param patient - PatientDTO
     * @return - Updated Patient object
     */
     public PatientDto addOrUpdatePatient(PatientDto patient) {
         /* find and update using mapper to support partial update.
              i.e, only the fields with not-null values will be updated.
             update need not pass in all the fields */
         logger.info(patient.toString());
         Patient newPatient = new Patient();//Patient.withDefaults();
         if (patient.getId() != null && patient.getId() != 0) {
             Optional<Patient> OptionalPatient = patientRepository.findById(patient.getId());
             if (OptionalPatient.isPresent()) {
                 //EntityMapper mapper = Mappers.getMapper(EntityMapper.class);
                 newPatient = OptionalPatient.get();
                 if(newPatient.getDeletedon() != null) {
                     throw new OperationNotPermitted("Patient is marked deleted. Cannot update deleted patient.");
                 }
             } else {
                 throw new OperationNotPermitted("Patient does not exist.");
             }
         }

         mapper.mapPatientDtoToPatient(patient, newPatient);
         logger.info(newPatient.toString());
         logger.info(patient.toString());
         logger.info(newPatient.toString());
         PatientDto patientDto = new PatientDto();
         mapper.mapPatientToPatientDto(patientRepository.save(newPatient), patientDto);
         return patientDto;
     }

    /**
     * deletePatient
     * Soft deletes a patient by setting deleted field to current date.
     * @param id - patient ID
     */
     public void deletePatient(Long id) {
        // Patient patient = new Patient(id);
        int affectedRows = patientRepository.softDelete(id);
        if(affectedRows == 0) {
            throw new OperationNotPermitted("Patient does not exist.");
        }
     }



}
