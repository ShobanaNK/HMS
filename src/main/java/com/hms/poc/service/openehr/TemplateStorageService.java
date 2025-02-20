package com.hms.poc.service.openehr;

import com.hms.poc.model.entity.TemplateStore;
import com.hms.poc.repository.openehr.TemplateRepository;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import org.apache.xmlbeans.XmlException;
import org.apache.xmlbeans.XmlOptions;
import org.openehr.schemas.v1.OPERATIONALTEMPLATE;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.xml.namespace.QName;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Service
public class TemplateStorageService {

    private final TemplateRepository templateRepository;
    private final Logger logger = LoggerFactory.getLogger(TemplateStorageService.class);

    public TemplateStorageService(TemplateRepository templateRepository) {
        this.templateRepository = templateRepository;
    }

    /**
     * storeTemplate
     *
     * @param operationaltemplate
     * @return String - SAved template Id.
     */
    public String storeTemplate(OPERATIONALTEMPLATE operationaltemplate) {
        String templateId = operationaltemplate.getTemplateId().getValue();

        XmlOptions opts = new XmlOptions();
        opts.setSaveSyntheticDocumentElement(new QName("http://schemas.openehr.org/v1", "template"));
        TemplateStore templateStore = new TemplateStore(
                templateId,
                operationaltemplate.xmlText(opts)
        );

        if (templateRepository.findByTemplateId(templateId).isPresent()) {
            throw new InternalServerException(String.format("Template with template Id %s already exists", templateId));
        } else {
            TemplateStore templateStoreSaved = templateRepository.save(templateStore);
            return templateStoreSaved.templateId();
        }
    }

    public OPERATIONALTEMPLATE readTemplate(String templateId) {
        Optional<TemplateStore> templateStoreOptional= templateRepository.findByTemplateId(templateId);
        return templateStoreOptional.map(templateStore -> buildOperationalTemplate(templateStore.content())).orElse(null);
    }

    private static OPERATIONALTEMPLATE buildOperationalTemplate(String content) {
        InputStream inputStream = new ByteArrayInputStream(content.getBytes(StandardCharsets.UTF_8));

        org.openehr.schemas.v1.TemplateDocument document;
        try {
            document = (org.openehr.schemas.v1.TemplateDocument) org.openehr.schemas.v1.TemplateDocument.Factory.parse(inputStream);
        } catch (XmlException | IOException e) {
            throw new InternalServerException(e.getMessage());
        }

        return document.getTemplate();
    }
}
