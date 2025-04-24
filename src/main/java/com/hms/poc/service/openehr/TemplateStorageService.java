package com.hms.poc.service.openehr;

import com.hms.poc.model.entity.TemplateStore;
import com.hms.poc.repository.openehr.TemplateRepository;
import com.hms.poc.service.common.FileStorageService;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import org.apache.xmlbeans.XmlException;
import org.apache.xmlbeans.XmlOptions;
import org.openehr.schemas.v1.OPERATIONALTEMPLATE;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.xml.namespace.QName;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Optional;

@Service
public class TemplateStorageService {

    private final TemplateRepository templateRepository;
    private final FileStorageService fileStorageService;
    @Value("${storage.store_templates_locally}")
    private Boolean storeTemplateLocally;
    private final Logger logger = LoggerFactory.getLogger(TemplateStorageService.class);

    public TemplateStorageService(TemplateRepository templateRepository, FileStorageService fileStorageService) {
        this.templateRepository = templateRepository;
        this.fileStorageService = fileStorageService;
    }

    /**
     * storeTemplate
     *
     * @param operationaltemplate
     * @return String - SAved template Id.
     */
    public String storeTemplate(OPERATIONALTEMPLATE operationaltemplate) {
        String templateId = operationaltemplate.getTemplateId().getValue();
        String archetypeId = operationaltemplate.getDefinition().getArchetypeId().getValue();
        if (templateRepository.findByTemplateId(templateId).isPresent()) {
            throw new InternalServerException(String.format("Template with template Id %s already exists", templateId));
        } else {
            XmlOptions opts = new XmlOptions();
            String storedPath = null;
            opts.setSaveSyntheticDocumentElement(new QName("http://schemas.openehr.org/v1", "template"));
            String content = operationaltemplate.xmlText(opts);
            if (storeTemplateLocally) {
                fileStorageService.storeTemplate(templateId, content);
                content = null;
            } else {
                logger.error("Please enable local storage of templates via storage.store_templates_locally properties.");
                throw new InternalServerException("Could not store template.");
            }
            TemplateStore templateStore = new TemplateStore(
                    templateId,
                    archetypeId
            );

            TemplateStore templateStoreSaved = templateRepository.save(templateStore);
            return templateStoreSaved.templateId();
        }
    }

    public OPERATIONALTEMPLATE readTemplate(String templateId) {
        Optional<TemplateStore> templateStoreOptional= templateRepository.findByTemplateId(templateId);
        if (templateStoreOptional.isEmpty()) {
            logger.error("Unknown templateid {}", templateId);
            throw new InternalServerException(String.format("Unknown template %s", templateId));
        }
        return templateStoreOptional.map(templateStore -> buildOperationalTemplate(templateStore.templateId())).orElse(null);
    }

    private OPERATIONALTEMPLATE buildOperationalTemplate(String templateId) {
        byte[] contentbytes = fileStorageService.readTemplate(templateId);
        InputStream inputStream = new ByteArrayInputStream(contentbytes);

        org.openehr.schemas.v1.TemplateDocument document;
        try {
            document = org.openehr.schemas.v1.TemplateDocument.Factory.parse(inputStream);
        } catch (XmlException | IOException e) {
            throw new InternalServerException(e.getMessage());
        }

        return document.getTemplate();
    }
}
