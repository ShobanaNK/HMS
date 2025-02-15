package com.hms.poc.service.openehr;

import java.io.IOException;
import java.io.InputStream;
import java.text.MessageFormat;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.UUID;

import com.hms.poc.utilities.Exceptions.HMSBadParams;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import com.hms.poc.utilities.openehr.TemplateMetaData;
import org.apache.commons.lang3.tuple.Pair;
import org.apache.xmlbeans.XmlException;
import org.ehrbase.openehr.sdk.webtemplate.model.WebTemplate;
import org.ehrbase.openehr.sdk.webtemplate.parser.OPTParser;
import org.openehr.schemas.v1.OPERATIONALTEMPLATE;
import org.openehr.schemas.v1.TemplateDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.Cache;
import org.springframework.stereotype.Service;

import com.hms.poc.utilities.openehr.TemplateUtils;

/**
 * Lookup and caching for Web and Operational Templates
 */
@Service
// This service is not @Transactional since we only want to get DB connections when we really need to and an already
// running transaction is propagated anyway
public class KnowledgeCacheService {

    public static final String ELEMENT = "ELEMENT";
    private final Logger log = LoggerFactory.getLogger(this.getClass());

    private final TemplateStorage templateStorage;

    public KnowledgeCacheService(TemplateStorage templateStorage) {
        this.templateStorage = templateStorage;
    }

    private static OPERATIONALTEMPLATE buildOperationalTemplate(InputStream content) {
        try {
            TemplateDocument document = (TemplateDocument) TemplateDocument.Factory.parse(content);
            return document.getTemplate();
        } catch (XmlException | IOException e) {
            throw new HMSBadParams(e.getMessage());
        }
    }


    public String addOperationalTemplate(OPERATIONALTEMPLATE template) {
        return addOperationalTemplateIntern(template, false);
    }

    private String addOperationalTemplateIntern(OPERATIONALTEMPLATE template, boolean overwrite) {
        validateTemplate(template);

        String templateId;
        try {
            templateId = TemplateUtils.getTemplateId(template);
        } catch (IllegalArgumentException a) {
            throw new HMSBadParams("Invalid template input content");
        }

        boolean canOverwrite = templateStorage.allowTemplateOverwrite() || overwrite;

        // pre-check: if already existing throw proper exception
        if (!canOverwrite && retrieveOperationalTemplate(templateId).isPresent()) {
            throw new InternalServerException(
                    "Operational template with this template ID already exists: " + templateId);
        }

        TemplateMetaData templateMetaData = templateStorage.storeTemplate(template);
        return templateId;
    }


    public String adminUpdateOperationalTemplate(InputStream content) {
        OPERATIONALTEMPLATE template = buildOperationalTemplate(content);
        return addOperationalTemplateIntern(template, true);
    }


    public List<TemplateMetaData> listAllOperationalTemplates() {
        List<TemplateMetaData> templateMetaData = templateStorage.listAllOperationalTemplates();
        log.info("Updating WebTemplate cache for all {} templates", templateMetaData.size());
        return templateMetaData;
    }


    public Map<UUID, String> findAllTemplateIds() {
        return templateStorage.findAllTemplateIds();
    }


    public Optional<OPERATIONALTEMPLATE> retrieveOperationalTemplate(String key) {
        log.debug("retrieveOperationalTemplate({})", key);
        return templateStorage.readTemplate(key).map(TemplateMetaData::getOperationaltemplate);
    }

    /**
     * {@inheritDoc}
     */

    public void deleteOperationalTemplate(OPERATIONALTEMPLATE template) {
        // Remove template from storage
        String templateId = TemplateUtils.getTemplateId(template);
        Optional<UUID> internalId = findUuidByTemplateId(templateId);
        templateStorage.deleteTemplate(templateId);
    }


    public int deleteAllOperationalTemplates() {
        List<Pair<UUID, String>> deletedTemplates = templateStorage.deleteAllTemplates();
        return deletedTemplates.size();
    }


    public Optional<String> findTemplateIdByUuid(UUID uuid) {
        String templateId = templateStorage.findTemplateIdByUuid(uuid).orElseThrow();
        return Optional.of(templateId);
    }

    public Optional<UUID> findUuidByTemplateId(String templateId) {
        UUID internalId =
                templateStorage.findUuidByTemplateId(templateId).orElseThrow();
        return Optional.of(internalId);
    }

    public WebTemplate getWebTemplate(String templateId) {
        return retrieveWebTemplate(templateId);
    }

    private WebTemplate retrieveWebTemplate(String templateId) {

        return retrieveOperationalTemplate(templateId)
                .map(this::buildWebTemplate)
                .orElseThrow(() ->
                        new IllegalArgumentException("Could not retrieve template for template Id: " + templateId));
    }

    private WebTemplate buildWebTemplate(OPERATIONALTEMPLATE operationaltemplate) {
        try {
            return new OPTParser(operationaltemplate).parse();
        } catch (RuntimeException e) {
            throw new IllegalArgumentException(String.format("Invalid template: %s", e.getMessage()));
        }
    }

    /**
     * Validates that the given template is valid and supported by EHRbase.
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

    private static <T> Optional<T> handleCacheMismatch(Cache.ValueRetrievalException ex) {
        Throwable cause = ex.getCause();
        return switch (cause) {
            // No template with that UUID exists
            case NoSuchElementException __ -> Optional.empty();
            case RuntimeException re -> throw re;
            default -> throw ex;
        };
    }
}

