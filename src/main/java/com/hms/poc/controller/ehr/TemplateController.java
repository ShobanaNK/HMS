package com.hms.poc.controller.ehr;

import com.hms.poc.service.openehr.TemplateService;
import com.hms.poc.utilities.Exceptions.HMSBadParams;
import org.apache.xmlbeans.XmlException;
import org.openehr.schemas.v1.TemplateDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URI;
import java.nio.charset.StandardCharsets;

@Controller
@RequestMapping("/ehr/template")
public class TemplateController extends OpenEHRBaseController{

    private final TemplateService templateService;
    private final Logger logger = LoggerFactory.getLogger(TemplateController.class);

    public TemplateController(TemplateService templateService) {
        this.templateService = templateService;
    }

    @PostMapping(consumes = {MediaType.APPLICATION_XML_VALUE},
            produces = {MediaType.APPLICATION_XML_VALUE})
    @ResponseStatus(value = HttpStatus.CREATED)
    public ResponseEntity createTemplate(@RequestBody String template){
        // create template
        String templateId;
        try (var input = new ByteArrayInputStream(template.getBytes(StandardCharsets.UTF_8))) {
            TemplateDocument document = (TemplateDocument) TemplateDocument.Factory.parse(input);
            templateId = templateService.create(document.getTemplate());
        } catch (XmlException | IOException e) {
            throw new HMSBadParams("Could not parse input templare " + e.getMessage());
        }

        // initialize HTTP 201 Created body builder
        ResponseEntity.BodyBuilder bodyBuilder =
                templateResponseBuilder(HttpStatus.CREATED, templateId, MediaType.APPLICATION_XML);

        String responseTemplate =
                templateService.findOperationalTemplate(templateId);
        return bodyBuilder.body(responseTemplate);
    }

    private ResponseEntity.BodyBuilder templateResponseBuilder(
            HttpStatus status, String templateId, MediaType mediaType) {

        URI uri = createLocationUri(EHR, TEMPLATE, templateId);

        // initialize HTTP 201 Created body builder
        return ResponseEntity.status(status)
                .location(uri)
                .contentType(mediaType)
                .eTag("\"%s\"".formatted(templateId));
    }

}
