package com.hms.poc.service.openehr;

import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.hms.poc.repository.openehr.CompositionRepository;
import com.hms.poc.repository.openehr.implementation.TemplateStoreRepository;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import com.hms.poc.utilities.openehr.TemplateMetaData;
import com.hms.poc.utilities.openehr.TemplateUtils;
import org.apache.commons.lang3.tuple.Pair;
import org.openehr.schemas.v1.OPERATIONALTEMPLATE;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TemplateStorage {

    private static final String PROP_ALLOW_TEMPLATE_OVERWRITE = "ehrbase.template.allow-overwrite";

    private static final Logger log = LoggerFactory.getLogger(TemplateStorage.class);

    private final CompositionRepository compositionRepository;

    private final TemplateStoreRepository templateStoreRepository;

    private final boolean allowTemplateOverwrite;

    public TemplateStorage(
            @Lazy CompositionRepository compositionRepository,
            TemplateStoreRepository templateStoreRepository,
            @Value("${" + PROP_ALLOW_TEMPLATE_OVERWRITE + ":false}") boolean allowTemplateOverwrite) {

        this.compositionRepository = compositionRepository;
        this.templateStoreRepository = templateStoreRepository;
        this.allowTemplateOverwrite = allowTemplateOverwrite;

        if (allowTemplateOverwrite) {
            log.warn(
                    "Template overwriting is enabled, this is not recommended for production use and can lead to unexpected behavior, consider disabling {}",
                    PROP_ALLOW_TEMPLATE_OVERWRITE);
        }
    }


    public boolean allowTemplateOverwrite() {
        return allowTemplateOverwrite;
    }

    public List<TemplateMetaData> listAllOperationalTemplates() {
        return templateStoreRepository.findAll();
    }

    public Map<UUID, String> findAllTemplateIds() {
        return templateStoreRepository.findAllTemplateIds();
    }

    public TemplateMetaData storeTemplate(OPERATIONALTEMPLATE template) {
        String templateId = TemplateUtils.getTemplateId(template);
        if (findUuidByTemplateId(templateId).isEmpty()) {
            return templateStoreRepository.store(template);
        } else {
            boolean templateUsed = false;//for testing. compositionRepository.isTemplateUsed(templateId);
            if (templateUsed) {
                if (allowTemplateOverwrite) {
                    log.warn(
                            "Updating template {} that is in use by at least one composition because {} is enabled",
                            templateId,
                            PROP_ALLOW_TEMPLATE_OVERWRITE);
                } else {
                    // There are compositions using this template -> Return list of uuids
                    throw new InternalServerException(
                            "Cannot update template %s since it is used by at least one composition"
                                    .formatted(templateId));
                }
            }
            return templateStoreRepository.update(template);
        }
    }

    public Optional<TemplateMetaData> readTemplate(String templateId) {
        return templateStoreRepository.findByTemplateId(templateId);
    }

    private void checkUsages() {
        List<String> usedTemplateIds = templateStoreRepository.getTemplateUsages();
        if (!usedTemplateIds.isEmpty()) {
            boolean single = usedTemplateIds.size() == 1;
            throw new InternalServerException("Cannot delete %s %s since %s used by at least one composition"
                    .formatted(
                            single ? "template" : "templates",
                            String.join(", ", usedTemplateIds),
                            single ? "it is" : "they are"));
        }
    }

    /**
     * {@inheritDoc}
     */
    public void deleteTemplate(String templateId) {
        boolean templateUsed = false;//for testing. compositionRepository.isTemplateUsed(templateId);
        if (templateUsed) {
            // There are compositions using this template -> Return list of uuids
            throw new InternalServerException(
                    "Cannot delete template %s since it is used by at least one composition".formatted(templateId));
        }
        templateStoreRepository.delete(templateId);
    }

    public List<Pair<UUID, String>> deleteAllTemplates() {
        checkUsages();

        return templateStoreRepository.findAll().stream()
                .map(t -> {
                    String templateId = TemplateUtils.getTemplateId(t.getOperationaltemplate());
                    templateStoreRepository.delete(templateId);
                    return Pair.of(t.getInternalId(), templateId);
                })
                .toList();
    }

    public Optional<String> findTemplateIdByUuid(UUID uuid) {
        return templateStoreRepository.findTemplateIdByUuid(uuid);
    }

    public Optional<UUID> findUuidByTemplateId(String templateId) {
        return templateStoreRepository.findUuidByTemplateId(templateId);
    }
}

