package com.hms.poc.service.openehr;

import com.hms.poc.model.entity.PatientEhr;
import com.hms.poc.repository.EhrRepository;
import com.hms.poc.service.PatientService;
import com.hms.poc.utilities.Exceptions.HMSEntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class EhrService {

    private final EhrRepository ehrRepository;
    private final Logger logger = LoggerFactory.getLogger(EhrService.class);
    private final PatientService patientService;

    public EhrService(EhrRepository ehrRepository, PatientService patientService){
        this.ehrRepository = ehrRepository;
        this.patientService = patientService;
    }

    /**
     * getEhrId
     *
     * Returns the existing Ehr Id if EHR exists for the given patient.
     * Else creates an EHR and returns its ID.
     * @param patientId
     */
    public Long getEhrId(Long patientId) {
        if(!patientService.isActivePatient(patientId)) throw new HMSEntityNotFoundException(String.format("Patient - %d does not exist.", patientId));

        Optional<PatientEhr> pEhr = ehrRepository.findEhrByPatientId(patientId);
        if(pEhr.isPresent()){
            return pEhr.get().id();
        } else{
            return ehrRepository.save(new PatientEhr(null,patientId)).id();
        }
    }
}
