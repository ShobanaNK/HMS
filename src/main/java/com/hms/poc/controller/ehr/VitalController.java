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
import com.nedap.archie.rm.generic.PartyIdentified;
import org.ehrbase.openehr.sdk.generator.commons.shareddefinition.Language;
import org.ehrbase.openehr.sdk.generator.commons.shareddefinition.Territory;
import org.ehrbase.openehr.sdk.serialisation.dto.DefaultValuesProvider;
import org.ehrbase.openehr.sdk.serialisation.dto.GeneratedDtoToRmConverter;
import org.ehrbase.openehr.sdk.validation.ConstraintViolation;
import org.ehrbase.openehr.sdk.validation.ConstraintViolationException;
import org.ehrbase.openehr.sdk.webtemplate.templateprovider.TemplateProvider;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;

import java.io.FileNotFoundException;
import java.net.URI;
import java.time.OffsetDateTime;
import java.util.ArrayList;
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

@Controller
@RequestMapping("/ehr/{ehrId}/vitals")
public class VitalController extends OpenEHRBaseController{

    private final Logger logger = LoggerFactory.getLogger(VitalController.class);
    private final CompositionService compositionService;

    public VitalController(CompositionService compositionService) {
        this.compositionService = compositionService;
    }

    @PostMapping
    public ResponseEntity<String> storeVitals(
            @PathVariable(value = "ehrId") String ehrIdString,
            @RequestBody VitalSign vitalSign) throws FileNotFoundException {

        Long ehrId;
        if (ehrIdString != null) {
            ehrId = Long.valueOf(ehrIdString);
        } else {
            throw new HMSBadParams("EhrId must be present.");
        }
        Long compositionId = null;

        VitalSignsComposition vitalSignsComposition = new VitalSignsComposition();

        BodyMassIndexObservation bodyMassIndexObservation = new BodyMassIndexObservation();
        BodyMassIndexAnyEventChoice bodyMassIndexAnyEventChoice = new BodyMassIndexAnyEventPointEvent();
        bodyMassIndexAnyEventChoice.setBodyMassIndexMagnitude(vitalSign.bodyMassIndex());
        //bodyMassIndexAnyEventChoice.setBodyMassIndexUnits("kg/m2"); // should be from template itself

        OffsetDateTime recordedTime = vitalSign.recordedTime();
        if (recordedTime == null) {
            recordedTime = OffsetDateTime.now();
        }
        bodyMassIndexAnyEventChoice.setTimeValue(recordedTime);
        bodyMassIndexObservation.setAnyEvent(new ArrayList<>());
        bodyMassIndexObservation.getAnyEvent().add(bodyMassIndexAnyEventChoice);
        bodyMassIndexObservation.setLanguage(Language.EN); //?? from defaults provider
        bodyMassIndexObservation.setSubject(new PartyIdentified(null,"Sample",null)); //??

        vitalSignsComposition.setBodyMassIndex(bodyMassIndexObservation);

        vitalSignsComposition.setTerritory(Territory.IN); //??
        //vitalSignsComposition.setLanguage(Language.EN); //??
        vitalSignsComposition.setComposer(new PartyIdentified(null, "Test", null)); // from defaults
        vitalSignsComposition.setStartTimeValue(recordedTime);



        TemplateProvider provider = compositionService.createTemplateProvider();

        //DefaultProviderContext context = new DefaultProviderContext(webTemplate);
        DefaultValuesProvider defaultProvider = new TemplateDefaultValuesProvider();
        GeneratedDtoToRmConverter converter = new GeneratedDtoToRmConverter(provider, defaultProvider);
        Composition compoObj = (Composition) converter.toRMObject(vitalSignsComposition);
        //CompositionEntity entity = vitalSignsComposition;
        //CanonicalJson jsonSer = new CanonicalJson();
        //String json = jsonSer.marshal(rmObject);

        //System.out.println("RAW JSON Composition:\n" + json);


        //InputStream templateStream = new FileInputStream("Vital signs.opt");
        /*WebTemplate webTemplate = new WebTemplateBuilder().build(templateStream);

        Map<String, Object> flatMap = new HashMap<>();
        flatMap.put("vital_signs2/context/start_time", "2025-02-25T08:23:42.132Z");
        flatMap.put("vital_signs2/composer|name", "TEst");
        flatMap.put("vital_signs2/territory|code", "IN");
        flatMap.put("vital_signs2/territory|terminology", "ISO_3166-1");
        flatMap.put("vital_signs2/body_mass_index/any_event/body_mass_index|magnitude", 34);

        Composition composition = webTemplate.convertFromFlatToRaw(flatMap);*/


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
}
