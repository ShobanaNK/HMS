package com.hms.poc.controller.ehr;

import com.hms.poc.model.dto.TemplateDto;
import com.hms.poc.service.openehr.TemplateService;
import com.hms.poc.utilities.Exceptions.HMSBadParams;
import org.apache.xmlbeans.XmlException;
import org.ehrbase.openehr.sdk.webtemplate.model.WebTemplate;
import org.openehr.schemas.v1.TemplateDocument;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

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
            TemplateDocument document = TemplateDocument.Factory.parse(input);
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

    @GetMapping(
            path = "/{template_id}/webtemplate")
    public ResponseEntity<WebTemplate> getWebTemplate(
            @PathVariable(value = "template_id") String templateId) {

        final WebTemplate webTemplate = templateService.findTemplate(templateId);

        return ResponseEntity.ok()
                .location(createLocationUri(EHR, TEMPLATE, templateId, WEB_TEMPLATE))
                .body(webTemplate);
    }

    @GetMapping(
            path = "/{template_id}/getelements")
    public ResponseEntity<TemplateDto> getTemplateElements(
            @PathVariable(value = "template_id") String templateId) {

        TemplateDto templateDto = templateService.getTemplateElements(templateId);

        return ResponseEntity.ok()
                .location(createLocationUri(EHR, TEMPLATE, templateId, GET_ELEMENTS))
                .body(templateDto);
    }

    private ResponseEntity.BodyBuilder templateResponseBuilder(
            HttpStatus status, String templateId, MediaType mediaType) {

        URI uri = createLocationUri(EHR, TEMPLATE, templateId, GET_ELEMENTS);

        // initialize HTTP 201 Created body builder
        return ResponseEntity.status(status)
                .location(uri)
                .contentType(mediaType)
                .eTag("\"%s\"".formatted(templateId));
    }
}
