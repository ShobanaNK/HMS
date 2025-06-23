package com.hms.poc.ai.tools;

import com.hms.poc.service.openehr.EHRService;
import com.hms.poc.service.openehr.TemplateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.stereotype.Service;

import java.util.Map;


@Service
public class EHRTools{

    private final Logger logger = LoggerFactory.getLogger(EHRTools.class);
    private final EHRService ehrService;
    private final TemplateService templateService;


    public EHRTools(EHRService ehrService, TemplateService templateService) {
        this.ehrService = ehrService;
        this.templateService = templateService;
    }

    @Tool(description = "Get all archetypes available in the system.")
    public Map getArchetypes() {
        logger.info("getting available archetypes");
        return templateService.fetchArchetypes();
    }

    @Tool(description = "Given the patient id and the archetype id, returns a Map of observation values for the archetype for the patient. The key is the date of the observation in MM/dd/yyyy format and the value is the observation value.")
    public Map getObservationValues(Long patientId, Long archetypeId) {
        logger.info(String.format("getting observations for patient %d and archetype %d", patientId, archetypeId));
        return ehrService.getObservation(patientId, archetypeId);
    }
}
