package com.hms.poc.controller.ehr;

import com.hms.poc.service.openehr.CompositionService;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import com.nedap.archie.rm.composition.Composition;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@Controller
@RequestMapping("/ehr/{ehrId}/composition")
public class CompositionController extends OpenEHRBaseController {
    private final CompositionService compositionService;
    private final Logger logger = LoggerFactory.getLogger(CompositionController.class);


    public CompositionController(CompositionService compositionService) {
        this.compositionService = compositionService;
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

        // create composition
        Composition compoObj = compositionService.buildComposition(composition, templateId);
        Long compositionId = compositionService
                .create(Long.parseLong(ehrIdString), compoObj)
                .orElseThrow(() -> new InternalServerException("Failed to create composition"));

        // Construct response headers
        HttpHeaders respHeaders = new HttpHeaders();
        URI uri = createLocationUri(EHR, ehrIdString, COMPOSITION, compositionId.toString());
        respHeaders.setLocation(uri);

        // not returning any data in body for now.
        // Need to get the composition by ID from database and send it as response data.


        return ResponseEntity.noContent()
                                .headers(respHeaders)
                                .build();
    }
}
