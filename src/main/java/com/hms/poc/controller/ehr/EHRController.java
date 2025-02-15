package com.hms.poc.controller.ehr;

import com.hms.poc.model.dto.PatientDto;
import com.hms.poc.service.CompositionService;
import com.hms.poc.service.PatientService;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import com.hms.poc.utilities.SystemService;
import com.hms.poc.utilities.constants.ViewConstants;
import com.hms.poc.utilities.openehr.CompositionRepresentation;
import com.hms.poc.utilities.openehr.OpenEHRMediaType;
import org.ehrbase.openehr.sdk.response.dto.CompositionResponseData;
import org.ehrbase.openehr.sdk.response.dto.ehrscape.CompositionDto;
import org.ehrbase.openehr.sdk.response.dto.ehrscape.StructuredString;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;

import java.net.URI;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Supplier;

import static com.hms.poc.controller.ehr.HttpRestContext.EHR_ID;
import static com.hms.poc.controller.ehr.HttpRestContext.TEMPLATE_ID;
import static org.apache.commons.lang3.StringUtils.isBlank;
import static org.springframework.web.util.UriComponentsBuilder.fromPath;

@Controller
@RequestMapping("/ehr")
public class EHRController extends OpenEHRController {

    private final SystemService systemService;
    private final CompositionService compositionService;
    private final Logger logger = LoggerFactory.getLogger(EHRController.class);


    public EHRController(SystemService systemService, CompositionService compositionService) {
        this.systemService = systemService;
        this.compositionService = compositionService;
        logger.info("PatientEHRController controller invoked...");
    }

/*
    @GetMapping
    public ModelAndView loadPatientEHRPage(@PathVariable Long patientId) {
        PatientDto patient = patientService.getPatientById(patientId);

        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("patient", patient);
        modelAndView.setViewName(ViewConstants.MANAGE_PATIENT_EHR.getDescription());

        return modelAndView;
    }
*/
    @PostMapping(
            value = "/{ehrId}/composition",
            consumes = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_XML_VALUE,
                    OpenEHRMediaType.APPLICATION_WT_FLAT_SCHEMA_JSON_VALUE,
                    OpenEHRMediaType.APPLICATION_WT_STRUCTURED_SCHEMA_JSON_VALUE
            })
    @ResponseStatus(value = HttpStatus.CREATED)
    public ResponseEntity createComposition(
            @RequestHeader(value = "openEHR-VERSION", required = false) String openehrVersion,
            @RequestHeader(value = "openEHR-AUDIT_DETAILS", required = false) String openehrAuditDetails,
            @RequestHeader(value = CONTENT_TYPE) String contentType,
            @RequestHeader(value = ACCEPT, required = false) String accept,
            @RequestHeader(value = PREFER, required = false) String prefer,
            @PathVariable(value = "ehrId") String ehrIdString,
            @RequestParam(value = "templateId", required = false) String templateId,
            @RequestParam(value = "format", required = false) String format,
            @RequestBody String composition) {

        var ehrId = getEhrUuid(ehrIdString);

        var requestRepresentation = extractCompositionRepresentation(contentType, format);
        var responseRepresentation = extractCompositionRepresentation(accept, format);

        var compoObj = compositionService.buildComposition(composition, requestRepresentation.format, templateId);
        var compositionUuid = compositionService
                .create(ehrId, compoObj)
                .orElseThrow(() -> new InternalServerException("Failed to create composition"));
        URI uri = createLocationUri(EHR, ehrId.toString(), COMPOSITION, compositionUuid.toString());

        // whatever is required by REST spec - CONTENT_TYPE only needed for 201, so handled separately
        List<String> headerList = Arrays.asList(LOCATION, ETAG, LAST_MODIFIED);

        Optional<InternalResponse<CompositionResponseData>> respData = buildCompositionResponseData(
                ehrId,
                compositionUuid,
                1,
                responseRepresentation,
                uri,
                headerList,
                () -> null);

        // returns 201 with body + headers, 204 only with headers or 500 error depending on what processing above yields
        return respData.map(i -> Optional.ofNullable(i.getResponseData())
                        .map(StructuredString::getValue)
                        .map(j -> ResponseEntity.created(uri)
                                .headers(i.getHeaders())
                                .body(j))
                        // when the body is empty
                        .orElse(ResponseEntity.noContent()
                                .headers(i.getHeaders())
                                .build()))
                // when no response could be created at all
                .orElse(ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build());
    }

    /**
     * Builder method to prepare appropriate HTTP response. Flexible to either allow minimal or full
     * representation of resource.
     *
     * @param <T>                    Type of the response body
     * @param ehrId                  ID of the affected EHR
     * @param compositionId          ID of the composition
     * @param version                0 if latest, otherwise integer of specific version.
     * @param responseRepresentation Response Content-Type and {@link org.ehrbase.openehr.sdk.response.dto.ehrscape.CompositionFormat}
     *                               the response should be delivered in, as given by request
     * @param uri                    Location of resource
     * @param headerList             List of headers to be set for response
     * @param factory                Lambda function to constructor of desired object
     * @return
     */
    private <T extends CompositionResponseData> Optional<InternalResponse<T>> buildCompositionResponseData(
            UUID ehrId,
            UUID compositionId,
            int version,
            CompositionRepresentation responseRepresentation,
            URI uri,
            List<String> headerList,
            Supplier<T> factory) {
        // create either CompositionResponseData or null (means no body, only headers incl. link to resource), via
        // lambda request
        T minimalOrRepresentation = factory.get();

        // do minimal scope steps
        // create and supplement headers with data depending on which headers are requested
        HttpHeaders respHeaders = new HttpHeaders();
        for (String header : headerList) {
            switch (header) {
                case LOCATION:
                    respHeaders.setLocation(uri);
                    break;
                case ETAG:
                    respHeaders.setETag(
                            "\"" + compositionId + "::" + systemService.getSystemId() + "::" + version + "\"");
                    break;
                case LAST_MODIFIED:
                    // TODO should be VERSION.commit_audit.time_committed.value which is not implemented yet - mock for
                    // now
                    respHeaders.setLastModified(123124442);
                    break;
                default:
                    // Ignore header
            }
        }

        String templateId = null;

        if (isBlank(templateId)) {
            templateId = "3840e547-f09c-48d3-9700-8e7c9e62b690";//compositionService.retrieveTemplateId(compositionId);
        }

        respHeaders.addIfAbsent(EHRbaseHeader.TEMPLATE_ID, templateId);

        HttpRestContext.register(
                EHR_ID,
                ehrId,
                HttpRestContext.LOCATION,
                getLocationUrl(compositionId, ehrId),
                TEMPLATE_ID,
                templateId);

        return Optional.of(new InternalResponse<>(minimalOrRepresentation, respHeaders));
    }

    private String getLocationUrl(UUID versionedObjectUid, UUID ehrId) {
        //if (version == 0) version = compositionService.getLastVersionNumber(versionedObjectUid);

        return fromPath("/{ehrSegment}/{ehrId}/{compositionSegment}/{compositionId}::{nodeName}::{version}")
                .build(EHR, ehrId.toString(), COMPOSITION, versionedObjectUid, systemService.getSystemId())
                .toString();
    }
}
