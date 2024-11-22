package com.hms.poc.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hms.poc.controller.common.HMSController;
import com.hms.poc.model.Patient;
import com.hms.poc.service.PatientService;
import com.hms.poc.utilities.Exceptions.AccessException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.GetMapping;


@RestController
@RequestMapping("/api/patients")
public class PatientController extends HMSController{

    private PatientService patientService;
    private Logger logger = LoggerFactory.getLogger(PatientController.class);

    public PatientController(PatientService patientService) {
        logger.info("Patient controller invoked...");
        this.patientService = patientService;
    }

    @GetMapping
    public Iterable<Patient> getPatients() {
        String useraccess = "YES";
        if (useraccess.equals("NO")) throw new AccessException("allpatients");
        return patientService.getPatients();
    }
}
