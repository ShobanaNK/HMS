package com.hms.poc.service.openehr;

import com.hms.poc.model.dto.TemplateDto;
import com.hms.poc.repository.openehr.TemplateRepository;
import com.hms.poc.utilities.Exceptions.HMSEntityNotFoundException;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import com.hms.poc.utilities.openehr.OptParser;
import org.apache.xmlbeans.XmlOptions;
import org.ehrbase.openehr.sdk.webtemplate.model.WebTemplate;
import org.openehr.schemas.v1.OPERATIONALTEMPLATE;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.xml.namespace.QName;
import java.util.HashMap;
import java.util.Map;

@Service
public class TemplateService {

    private final KnowledgeCacheService knowledgeCacheService;
    private final OptParser optParser;
    private final Logger logger = LoggerFactory.getLogger(TemplateService.class);
    private final TemplateRepository templateRepository;

    public TemplateService(KnowledgeCacheService knowledgeCacheService, OptParser optParser, TemplateRepository templateRepository){
        this.knowledgeCacheService = knowledgeCacheService;
        this.optParser = optParser;
        this.templateRepository = templateRepository;
    }

    public String create(OPERATIONALTEMPLATE operationaltemplate) {
        String templateId = knowledgeCacheService.addOperationalTemplate(operationaltemplate);

        // Parse and save the template elements
        // To Do - this can be sent to a queue and parsed by workers
        // or use virtual thread and span to run as a separate thread with a push notification.
        try {
            TemplateDto templateDto = optParser.parse(templateId);
            templateRepository.saveTemplateElements(templateDto);
            fetchArchetypes(); // reloads the archetypes in cache
        } catch (Exception ex) {
            logger.error("Exception occurred while paring the uploaded template : {}", templateId);
        }
        return templateId;
    }

    public String findOperationalTemplate(String templateId)
            throws InternalServerException {
        OPERATIONALTEMPLATE existingTemplate =
                this.knowledgeCacheService.retrieveOperationalTemplate(templateId);

        if (existingTemplate != null) {
            logger.info(String.format("Retrieved %s template successfully", templateId));
            XmlOptions opts = new XmlOptions();
            opts.setSaveSyntheticDocumentElement(new QName("http://schemas.openehr.org/v1", "template"));
            return existingTemplate.xmlText(opts);
        } else {
            throw new InternalServerException(String.format("Template with the specified id %s does not exist", templateId));
        }
    }

    public TemplateDto getTemplateElements(String templateId)
            throws InternalServerException {
        return optParser.parse(templateId);
    }

    public WebTemplate findTemplate(String templateId) {
        try {
            return knowledgeCacheService.getWebTemplate(templateId);
        } catch (NullPointerException | IllegalArgumentException e) {
            throw new HMSEntityNotFoundException(String.format("Template %s does not exist",templateId));
        } catch (Exception e) {
            throw new InternalServerException("Could not generate web template.");
        }
    }

    /**
     * Force populates the archetypes cache.
     * @return
     */
    public Map fetchArchetypes() {

        Map archetypes = templateRepository.fetchArchetypes();
        if (archetypes.isEmpty()) {
            Map<String, Long> sampleArchetypes = new HashMap();
            sampleArchetypes.put("Body mass index", 4L);
            sampleArchetypes.put("weight", 3L);
            return  sampleArchetypes;
        }
        return archetypes;
    }
}
