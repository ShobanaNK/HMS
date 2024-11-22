package com.hms.poc.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.hms.poc.controller.common.HMSController;
import com.hms.poc.model.Patient;
import com.hms.poc.service.PatientService;
import com.hms.poc.utilities.Exceptions.AccessException;

import org.springframework.web.bind.annotation.GetMapping;


@RestController
@RequestMapping("/api/patients")
public class PatientController extends HMSController{

    private PatientService patientService;

    public PatientController(PatientService patientService) {
        this.patientService = patientService;
    }

    @GetMapping
    public Iterable<Patient> getPatients() {
        String useraccess = "YES";
        if (useraccess.equals("NO")) throw new AccessException("allpatients");
        return patientService.getPatients();
    }
}
