package com.hms.poc.controller.ehr;

import com.hms.poc.model.entity.EHRObservation;
import com.hms.poc.model.entity.PatientEhr;
import com.hms.poc.service.openehr.EHRService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@Controller
@RequestMapping("/patient/{patientId}/ehr")
public class EHRController extends OpenEHRBaseController{
    private final EHRService ehrService;
    private final Logger logger = LoggerFactory.getLogger(EHRController.class);

    public EHRController(EHRService ehrService) {
        this.ehrService = ehrService;
    }

    @PostMapping
    @ResponseStatus(value = HttpStatus.CREATED)
    public ResponseEntity<String> create(@PathVariable Long patientId) {
        Long ehrId = ehrService.createEHR(patientId);
        return ResponseEntity.status(HttpStatus.CREATED)
                    .body(String.format("EHR created with ID - %d", ehrId));
    }

    @GetMapping
    public ResponseEntity<List<PatientEhr>> getEhrForPatient(@PathVariable Long patientId) {
        List<PatientEhr> ehrList =ehrService.getPatientEhrs(patientId);
        return ResponseEntity.status(HttpStatus.OK)
                .body(ehrList);
    }

    @GetMapping("/getobservation")
    public ResponseEntity<EHRObservation> getObservation(@RequestParam Long archetypeID,
                                                         @PathVariable Long patientId) {
        logger.info(String.format("Retrieving observation vales for patient id %d and archetype id %d", patientId, archetypeID));

        EHRObservation data = ehrService.getObservation(archetypeID, patientId, null);
        return ResponseEntity.status(HttpStatus.OK)
                .body(data);
    }
}
