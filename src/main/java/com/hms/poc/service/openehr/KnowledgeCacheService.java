package com.hms.poc.service.openehr;

import com.hms.poc.utilities.Exceptions.HMSBadParams;
import com.hms.poc.utilities.openehr.TemplateUtils;
import org.apache.xmlbeans.XmlException;
import org.ehrbase.openehr.sdk.webtemplate.model.WebTemplate;
import org.ehrbase.openehr.sdk.webtemplate.parser.OPTParser;
import org.openehr.schemas.v1.OPERATIONALTEMPLATE;
import org.openehr.schemas.v1.TemplateDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.text.MessageFormat;

/**
 * Lookup and caching for Web and Operational Templates
 */
@Service
public class KnowledgeCacheService {

    public static final String ELEMENT = "ELEMENT";
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private final TemplateStorageService templateStorageService;

    public KnowledgeCacheService(TemplateStorageService templateStorageService) {
        this.templateStorageService = templateStorageService;
    }

    private static OPERATIONALTEMPLATE buildOperationalTemplate(InputStream content) {
        try {
            TemplateDocument document = TemplateDocument.Factory.parse(content);
            return document.getTemplate();
        } catch (XmlException | IOException e) {
            throw new HMSBadParams(e.getMessage());
        }
    }

    /**
     * Returns the saved template id.
     */
    public String addOperationalTemplate(OPERATIONALTEMPLATE template) {
        validateTemplate(template);

        String templateId;
        try {
            templateId = TemplateUtils.getTemplateId(template);
        } catch (IllegalArgumentException a) {
            throw new HMSBadParams("Invalid template input content");
        }

        return templateStorageService.storeTemplate(template);
    }


    @Cacheable(cacheNames = "OpTemplates", key = "#templateId")
    public OPERATIONALTEMPLATE retrieveOperationalTemplate(String templateId) {
        log.debug("retrieveOperationalTemplate({})", templateId);

        return templateStorageService.readTemplate(templateId);
    }

    @Cacheable(cacheNames = "WebTemplates", key = "#templateId")
    public WebTemplate getWebTemplate(String templateId) {
        log.debug("getWebTemplate({})", templateId);
        return retrieveWebTemplate(templateId);
    }

    private WebTemplate retrieveWebTemplate(String templateId) {
        OPERATIONALTEMPLATE operationaltemplate = retrieveOperationalTemplate(templateId);
        if (operationaltemplate != null){
            return buildWebTemplate(operationaltemplate);
        } else{
            throw new IllegalArgumentException("Could not retrieve template for template Id: " + templateId);
        }
    }

    private WebTemplate buildWebTemplate(OPERATIONALTEMPLATE operationaltemplate) {
        try {
            return new OPTParser(operationaltemplate).parse();
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(String.format("Invalid template: %s", e.getMessage()));
        }
    }

    /**
     * Validates that the given template is valid.
     *
     * @param template the template to validate
     */
    private void validateTemplate(OPERATIONALTEMPLATE template) {
        if (template == null) {
            throw new HMSBadParams("Could not parse input template");
        }

        if (template.getConcept() == null || template.getConcept().isEmpty()) {
            throw new IllegalArgumentException("Supplied template has nil or empty concept");
        }

        if (template.getLanguage() == null || template.getLanguage().isNil()) {
            throw new IllegalArgumentException("Supplied template has nil or empty language");
        }

        if (template.getDefinition() == null || template.getDefinition().isNil()) {
            throw new IllegalArgumentException("Supplied template has nil or empty definition");
        }

        if (template.getDescription() == null || !template.getDescription().validate()) {
            throw new IllegalArgumentException("Supplied template has nil or empty description");
        }

        if (!TemplateUtils.isSupported(template)) {
            throw new IllegalArgumentException(MessageFormat.format(
                    "The supplied template is not supported (unsupported types: {0})",
                    String.join(",", TemplateUtils.UNSUPPORTED_RM_TYPES)));
        }
    }
}

