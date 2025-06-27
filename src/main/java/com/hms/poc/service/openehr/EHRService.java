package com.hms.poc.service.openehr;

import com.hms.poc.model.entity.EHRObservation;
import com.hms.poc.model.entity.PatientEhr;
import com.hms.poc.repository.openehr.EhrRepository;
import com.hms.poc.service.PatientService;
import com.hms.poc.utilities.Exceptions.HMSEntityNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Service;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Arrays;
import java.util.List;

@Service
public class EHRService {

    private final EhrRepository ehrRepository;
    private final Logger logger = LoggerFactory.getLogger(EHRService.class);
    private final PatientService patientService;
    private final TemplateService templateService;

    @Autowired
    private Environment environment;

    public EHRService(EhrRepository ehrRepository, PatientService patientService, TemplateService templateService){
        this.ehrRepository = ehrRepository;
        this.patientService = patientService;
        this.templateService = templateService;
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

    public EHRObservation getObservation(Long archetypeId, Long patientId, Long ehrId) {

        String archetypeName = templateService.getArchetypes().get(archetypeId);
        EHRObservation data = new EHRObservation(archetypeId, archetypeName, null);

        if (data.records().isEmpty() && Arrays.asList(environment.getActiveProfiles()).contains("dev")) {
            try {
                SimpleDateFormat fmt = new SimpleDateFormat("MM/dd/yyyy");
                data.records().add(new EHRObservation.EHRRecord(fmt.parse("01/20/2024"), "20", "points"));
                data.records().add(new EHRObservation.EHRRecord(fmt.parse("06/20/2024"), "35", "points"));
                data.records().add(new EHRObservation.EHRRecord(fmt.parse("12/20/2024"), "50", "points"));
            } catch (ParseException e) {
                logger.error(e.getMessage());
                throw new RuntimeException(e);
            }
        }
        return data;
    }
}
