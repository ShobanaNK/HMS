package com.hms.poc.controller.ehr;

import com.hms.poc.model.dto.CompositionDto;
import com.hms.poc.service.openehr.CompositionService;
import com.hms.poc.service.openehr.EHRService;
import com.hms.poc.utilities.Exceptions.HMSBadParams;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import com.nedap.archie.rm.composition.Composition;
import org.ehrbase.openehr.sdk.validation.ConstraintViolation;
import org.ehrbase.openehr.sdk.validation.ConstraintViolationException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.stream.Collectors;

@Controller
@RequestMapping("/ehr/{ehrId}/composition")
public class CompositionController extends OpenEHRBaseController {
    private final CompositionService compositionService;
    private final EHRService ehrService;
    private final Logger logger = LoggerFactory.getLogger(CompositionController.class);


    public CompositionController(CompositionService compositionService, EHRService ehrService) {
        this.compositionService = compositionService;
        this.ehrService = ehrService;
        logger.info("PatientEHRController controller invoked...");
    }

    @PostMapping
    @ResponseStatus(value = HttpStatus.CREATED)
    public ResponseEntity createComposition(
            @RequestHeader(value = CONTENT_TYPE) String contentType,
            @PathVariable(value = "ehrId") String ehrIdString,
            @RequestParam(value = "templateId") String templateId,
            @RequestParam(value = "format", required = false) String format,
            @RequestBody String composition) {

        Long ehrId;
       if (ehrIdString != null) {
            ehrId = Long.valueOf(ehrIdString);
        } else {
            throw new HMSBadParams("EhrId must be present.");
        }
        Long compositionId = null;

        try {
            // create composition
            Composition compoObj = compositionService.buildComposition(composition, templateId);
            compositionId = compositionService
                    .create(ehrId, compoObj, templateId)
                    .orElseThrow(() -> new InternalServerException("Failed to create composition"));

            // Construct response headers
            HttpHeaders respHeaders = new HttpHeaders();
            URI uri = createLocationUri(EHR, ehrId.toString(), COMPOSITION, compositionId.toString());
            respHeaders.setLocation(uri);

            // not returning any data in body for now.
            // Need to get the composition by ID from database and send it as response data.

            CompositionDto newComposition = compositionService.read(compositionId);
            return ResponseEntity.status(HttpStatus.CREATED)
                                .headers(respHeaders)
                                .body(compositionService.serialise(newComposition));

        } catch (ConstraintViolationException e) {
            List<ConstraintViolation> violations = e.getConstraintViolations();
            String message = violations.stream()
                    .map(violation -> violation.getAqlPath() + ": " + violation.getMessage())
                    .collect(Collectors.joining(", "));
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(message);
        }
    }

    // TO DO - Add param to return as composition object.
    @GetMapping("/{compositionId}")
    public ResponseEntity getComposition(@PathVariable Long compositionId) {
        // TO DO - check for valid composition ID.
        CompositionDto newComposition = compositionService.read(compositionId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(compositionService.serialise(newComposition));
    }
}
