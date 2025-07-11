package com.hms.poc.controller.ehr;

import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.HashMap;
import java.util.Map;

@Tag(name = "Archetypes API", description = "To get details of the archetypes in the system.")
@Controller
@RequestMapping("/archetypes")
public class ArchetypeController extends OpenEHRBaseController{

    private final Logger logger = LoggerFactory.getLogger(EHRController.class);

    public ArchetypeController(){

    }

    @GetMapping
    public ResponseEntity<Map<String, Long>> getArchetypes() {
        Map<String, Long> sampleArchetypes = new HashMap();
        sampleArchetypes.put("Body mass index", 4L);
        return ResponseEntity.status(HttpStatus.OK)
                .body(sampleArchetypes);

    }
}
