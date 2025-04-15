package com.hms.poc.controller.ehr;

import com.hms.poc.model.dto.CompositionDto;
import com.hms.poc.model.ehr.VitalSign;
import com.hms.poc.model.ehr.vitalsignscomposition.VitalSignsComposition;
import com.hms.poc.model.ehr.vitalsignscomposition.definition.BodyMassIndexAnyEventChoice;
import com.hms.poc.model.ehr.vitalsignscomposition.definition.BodyMassIndexAnyEventPointEvent;
import com.hms.poc.model.ehr.vitalsignscomposition.definition.BodyMassIndexObservation;
import com.hms.poc.service.openehr.CompositionService;
import com.hms.poc.utilities.Exceptions.HMSBadParams;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import com.hms.poc.utilities.openehr.TemplateDefaultValuesProvider;
import com.nedap.archie.rm.composition.Composition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.parameters.RequestBody;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.ehrbase.openehr.sdk.serialisation.dto.DefaultValuesProvider;
import org.ehrbase.openehr.sdk.serialisation.dto.GeneratedDtoToRmConverter;
import org.ehrbase.openehr.sdk.serialisation.dto.RmToGeneratedDtoConverter;
import org.ehrbase.openehr.sdk.validation.ConstraintViolation;
import org.ehrbase.openehr.sdk.validation.ConstraintViolationException;
import org.ehrbase.openehr.sdk.webtemplate.templateprovider.TemplateProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.FileNotFoundException;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.stream.Collectors;

/*

https://github.com/ehrbase/openEHR_SDK

git clone https://github.com/ehrbase/openEHR_SDK.git
cd openEHR_SDK

mvn clean install

cd generator\target

java -jar .\generator-2.23.0-SNAPSHOT.jar generate -opt '.\Vital signs.opt' -out . -package com.poc

// copied the egnerated folder and its content (vitalsignscomposition) from sdk to model.ehr

 */
@Tag(name = "Vital Signs", description = "EHR APIs to manage patients vital signs.")
@RestController
@RequestMapping("/ehr/{ehrId}/vitals")
public class VitalController extends OpenEHRBaseController{

    private final Logger logger = LoggerFactory.getLogger(VitalController.class);
    private final CompositionService compositionService;

    public VitalController(CompositionService compositionService) {
        this.compositionService = compositionService;
    }

    @Operation(summary = "Store new vital sign data.")
    @PostMapping
    public ResponseEntity<VitalSign> storeVitals(
            @PathVariable(value = "ehrId") String ehrIdString,
            @RequestBody(description = "Vital signs details",
                required = true,
                content = @Content(schema = @Schema(implementation = VitalSign.class)))
            @org.springframework.web.bind.annotation.RequestBody VitalSign vitalSign) throws FileNotFoundException {

        Long ehrId;
        if (ehrIdString != null) {
            ehrId = Long.valueOf(ehrIdString);
        } else {
            throw new HMSBadParams("EhrId must be present.");
        }
        Long compositionId = null;

        VitalSignsComposition vitalSignsComposition = new VitalSignsComposition();

        // Add body mass index
        BodyMassIndexObservation bodyMassIndexObservation = new BodyMassIndexObservation();
        BodyMassIndexAnyEventChoice bodyMassIndexAnyEventChoice = new BodyMassIndexAnyEventPointEvent();
        bodyMassIndexAnyEventChoice.setBodyMassIndexMagnitude(vitalSign.bodyMassIndex());
        bodyMassIndexObservation.setAnyEvent(Arrays.asList(bodyMassIndexAnyEventChoice));
        vitalSignsComposition.setBodyMassIndex(bodyMassIndexObservation);

        // Convert to Composition RMObject
        TemplateProvider templateProvider = compositionService.createTemplateProvider();
        DefaultValuesProvider defaultProvider = new TemplateDefaultValuesProvider();
        GeneratedDtoToRmConverter converter = new GeneratedDtoToRmConverter(templateProvider, defaultProvider);
        Composition compoObj = (Composition) converter.toRMObject(vitalSignsComposition);

        try {
            // create composition
            String templateId = "Vital signs";
            //Composition compoObj = compositionService.buildComposition(composition, templateId);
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
            RmToGeneratedDtoConverter reverseConverter = new RmToGeneratedDtoConverter(templateProvider);
            VitalSignsComposition newVitalSignCOmposition = reverseConverter.toGeneratedDto(newComposition.composition(), VitalSignsComposition.class);
            System.out.println(newVitalSignCOmposition);


            // build new VitalSigns
            Long id = compositionId;
            Double temperature = null;
            if (newVitalSignCOmposition.getBodyTemperature() != null
                    && !newVitalSignCOmposition.getBodyTemperature().getAnyEvent().isEmpty()) {
                temperature = newVitalSignCOmposition.getBodyTemperature().getAnyEvent().get(0).getTemperatureMagnitude();
            }

            Double sys = null;
            Double dia = null;
            if (newVitalSignCOmposition.getBloodPressure() != null
                    && !newVitalSignCOmposition.getBloodPressure().getAnyEvent().isEmpty()) {
                sys = newVitalSignCOmposition.getBloodPressure().getAnyEvent().get(0).getSystolicMagnitude();

            }

            Double bmi = null;
            if (newVitalSignCOmposition.getBodyMassIndex() != null
                    && !newVitalSignCOmposition.getBodyMassIndex().getAnyEvent().isEmpty()) {
                bmi = newVitalSignCOmposition.getBodyMassIndex().getAnyEvent().get(0).getBodyMassIndexMagnitude();
            }

            OffsetDateTime recordedTime = null;
            if (newVitalSignCOmposition.getStartTimeValue() != null) {
                recordedTime = OffsetDateTime.from(newVitalSignCOmposition.getStartTimeValue());
            }

            VitalSign newVitalSign = new VitalSign(id, temperature, sys, dia, bmi, null, null, null, null, null, recordedTime);
            return  ResponseEntity.status(HttpStatus.CREATED)
                    .headers(respHeaders)
                    .body(newVitalSign);

        } catch (ConstraintViolationException e) {
            List<ConstraintViolation> violations = e.getConstraintViolations();
            String message = violations.stream()
                    .map(violation -> violation.getAqlPath() + ": " + violation.getMessage())
                    .collect(Collectors.joining(", "));
            return ResponseEntity.status(HttpStatus.UNPROCESSABLE_ENTITY)
                    .body(vitalSign);
        }
    }
}
