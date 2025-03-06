package com.hms.poc.service;

import com.hms.poc.model.PatientInsurance;
import com.hms.poc.repository.PatientInsuranceDBRepository;
import com.hms.poc.service.mapper.PatientInsuranceEntityMerger;
import com.hms.poc.utilities.Exceptions.HMSBadParams;
import com.hms.poc.utilities.Exceptions.HMSEntityNotFoundException;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import com.hms.poc.utilities.constants.MessageConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class PatientInsuranceService {
    private final PatientInsuranceDBRepository patientInsuranceDBRepository;
    private final Logger logger = LoggerFactory.getLogger(PatientInsuranceService.class);
    private final PatientInsuranceEntityMerger mapper;

    public PatientInsuranceService(PatientInsuranceDBRepository patientInsuranceDBRepository, PatientInsuranceEntityMerger mapper) {
        this.patientInsuranceDBRepository = patientInsuranceDBRepository;
        this.mapper =mapper;
    }

    public List<PatientInsurance> getPatientInsurances(Long patientId, Boolean includeDeleted) {
        return patientInsuranceDBRepository.findAllInsurancesForPatient(patientId, includeDeleted);
    }


    public PatientInsurance getpatientInsuranceById(Long id) {
        Optional<PatientInsurance> patientInsurance = patientInsuranceDBRepository.findById(id);
        return patientInsurance.orElse(null);
    }

    public PatientInsurance addPatientInsurance(Long patientId, PatientInsurance patientInsurance) {
        PatientInsurance insuranceToAdd = patientInsurance.withUpdatedDetails(patientId);
        return patientInsuranceDBRepository.save(insuranceToAdd);
    }


    public PatientInsurance updatePatientInsurance(Long insuranceId, PatientInsurance patientInsurance) {
        if (patientInsurance.id() != null && !patientInsurance.id().equals(insuranceId)) {
            throw new HMSBadParams(MessageConstants.PATIENT_INS_ID_MISMATCH_REQUEST.getDescription());
        }

        Optional<PatientInsurance> OptionalInsurance = patientInsuranceDBRepository.findById(insuranceId);
        if (OptionalInsurance.isPresent()) {
            PatientInsurance dbInsurance = OptionalInsurance.get();
            if(dbInsurance.deletedOn() != null) {
                throw new OperationNotPermitted(MessageConstants.PATIENT_INS_ALREADY_DELETED_UPDATE.getDescription());
            }
            // merge that data from dto and db to support partial update/ data from api.
            PatientInsurance insuranceToUpdate = mapper.mergeDTOtoDbInsurance(patientInsurance, dbInsurance);
            return patientInsuranceDBRepository.save(insuranceToUpdate);
        } else {
            throw new HMSEntityNotFoundException(MessageConstants.PATIENT_INS_NOT_EXISTS.getDescription());
        }
    }


    public int deletePatientInsurance(Long id) {
        return patientInsuranceDBRepository.softDelete(id);
    }
}
