package com.hms.poc.service;

import com.hms.poc.model.PatientProjection;
import com.hms.poc.model.dto.PatientDto;
import com.hms.poc.model.entity.Patient;
import com.hms.poc.repository.PatientDBRepository;
import com.hms.poc.service.mapper.PatientEntityMapper;
import com.hms.poc.utilities.Exceptions.HMSBadParams;
import com.hms.poc.utilities.Exceptions.HMSEntityNotFoundException;
import com.hms.poc.utilities.Exceptions.OperationAlreadyCompleted;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import com.hms.poc.utilities.constants.MessageConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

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
        return mapper.mapPatientListToPatientDtoList(patients);
    }

    public int getPatientsCount(Boolean includeDeleted, String namePattern, String gender, String aadharIdPattern){
        return patientRepository.getPatientsCount(includeDeleted, namePattern, gender, aadharIdPattern);
    }

    /**
     * getPatients
     *
     * Returns all patients associated with the user.
     *
     * @return List of patients
     */
     public List<PatientProjection> getPatients(int page, int size, Boolean includeDeleted, String namePattern, String gender, String aadharIdPattern) {
         int offset = (page - 1) * size;
         return patientRepository.findPatients(offset, size, includeDeleted, namePattern, gender, aadharIdPattern);//mapper.mapPatientListToPatientDtoList(patients);
     }

    /**
     * getPatientById
     *  Gets the patient details for the given ID
     * @param id - patient id
     * @return Patient
     */
     public PatientDto getPatientById(Long id) {
          Optional<Patient> patient = patientRepository.findById(id);
          if (patient.isPresent()) {
              return mapper.mapPatientToPatientDto(patient.get());
          }
          return null;
     }

    /**
     * addPatient
     *
     * Adds new patient
     * @param patient - PatientDTO
     * @return - Updated Patient object
     */
     public PatientDto addPatient(PatientDto patient) {
         Patient newPatient = mapper.mapPatientDtoToPatient(patient);
         return mapper.mapPatientToPatientDto(patientRepository.save(newPatient));
     }

    /**
     * updatePatient
     *
     * Updates patient by id
     * @param patientId - Long
     * @param patient - PatientDTO
     * @return - Updated Patient object
     */
    public PatientDto updatePatient(Long patientId, PatientDto patient) {
        if (patient.id().isPresent() && !patient.id().get().equals(patientId)) {
            throw new HMSBadParams(MessageConstants.PATIENT_ID_MISMATCH_REQUEST.getDescription());
        }
         /* find and update using mapper to support partial update.
              i.e, only the fields with not-null values will be updated.
             update need not pass in all the fields */
        Optional<Patient> OptionalPatient = patientRepository.findById(patientId);
        if (OptionalPatient.isPresent()) {
            Patient dbPatient = OptionalPatient.get();
            if(dbPatient.deletedOn() != null) {
                throw new OperationNotPermitted(MessageConstants.PATIENT_ALREADY_DELETED_UPDATE.getDescription());
            }
            // merge that data from dto and db to support partial update/ data from api.
            Patient newPatient = mapper.mergeDTOtoPatient(patient, dbPatient);
            return mapper.mapPatientToPatientDto(patientRepository.save(newPatient));
        } else {
            throw new HMSEntityNotFoundException(MessageConstants.PATIENT_NOT_EXISTS.getDescription());
        }
    }

    /**
     * deletePatient
     * Soft deletes a patient by setting deleted field to current date.
     * @param id - patient ID
     */
     public int deletePatient(Long id) {
        // Patient patient = new Patient(id);
         Optional<Patient> patient = patientRepository.findById(id);
         if (patient.isPresent()) {
             Patient dbPatient = patient.get();
             if (dbPatient.deletedOn() != null) {
                 throw new OperationAlreadyCompleted(String.format(MessageConstants.PATIENT_ALREADY_DELETED_DELETE.getDescription() + " by %s.", dbPatient.deletedBy()));
             }
             int affectedRows = patientRepository.softDelete(id);
             return affectedRows;
         } else {
             throw new HMSEntityNotFoundException(MessageConstants.PATIENT_NOT_EXISTS.getDescription());
         }

     }

    /**
     * Returns true if patients exists and is not soft deleted.
     * @param patientId
     * @return
     */
     public boolean isActivePatient(Long patientId) {
         return patientRepository.isActive(patientId);
     }
}
