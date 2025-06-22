package com.hms.poc.service.openehr;

import com.hms.poc.model.entity.PatientEhr;
import com.hms.poc.repository.openehr.EhrRepository;
import com.hms.poc.service.PatientService;
import com.hms.poc.utilities.Exceptions.HMSEntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class EHRService {

    private final EhrRepository ehrRepository;
    private final Logger logger = LoggerFactory.getLogger(EHRService.class);
    private final PatientService patientService;

    public EHRService(EhrRepository ehrRepository, PatientService patientService){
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
    public List<PatientEhr> getPatientEhrs(Long patientId) {
        return ehrRepository.listEhrByPatientId(patientId);
    }

    public Long createEHR(Long patientId) {
        if(!patientService.isActivePatient(patientId)) throw new HMSEntityNotFoundException(String.format("Patient - %d does not exist or inactive.", patientId));
        return ehrRepository.save(new PatientEhr(null,patientId)).id();
    }

    public Map getObservation(Long patientId, Long archetypeId) {
        Map data = new HashMap();
        data.put("01/20/2024", "20");
        data.put("06/20/2024", "35");
        data.put("12/20/2024", "50");

        return data;
    }
}
