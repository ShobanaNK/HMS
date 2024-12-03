package com.hms.poc.controller;

import com.hms.poc.service.HMSSecurityService;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import org.springframework.web.bind.annotation.*;

import com.hms.poc.controller.common.HMSController;
import com.hms.poc.model.Patient;
import com.hms.poc.service.PatientService;
import com.hms.poc.utilities.Exceptions.AccessException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;


@RestController
@RequestMapping("/api/patients")
public class PatientController extends HMSController{

    private final PatientService patientService;
    private final HMSSecurityService hmsSecurityService;
    private final Logger logger = LoggerFactory.getLogger(PatientController.class);

    public PatientController(PatientService patientService, HMSSecurityService hmsSecurityService) {
        logger.info("Patient controller invoked...");
        this.patientService = patientService;
        this.hmsSecurityService = hmsSecurityService;
        this.hmsSecurityService.enableFilters();
    }

    @GetMapping
    public Iterable<Patient> getAllPatients() {

        boolean isAuthorised = hmsSecurityService.isAuthorised("Test","VIEW_ALL_PATIENTS");
        if (!isAuthorised) throw new AccessException("VIEW_ALL_PATIENTS");

        logger.info("Getting all patients...");
        return patientService.getPatients();
    }

    @GetMapping("/{patientId}")
    public Patient getPatient(@PathVariable int patientId) {
        return patientService.getPatientById(patientId);
    }

    @PostMapping
    public Patient addPatient(Patient patient) {
        if (patient.id() != null) throw new OperationNotPermitted("Patient Id Exists - Please use Update instead of add");
        return patientService.addOrUpdatePatient(patient);
    }

    @PutMapping
    public Patient updatePatient(Patient patient) {
        if (patient.id() == null) throw new OperationNotPermitted("Patient Id not provided - Please use add instead of update");
        return patientService.addOrUpdatePatient(patient);
    }

    @DeleteMapping
    public String deletePatient(int patientId) {
        Patient patient = patientService.getPatientById(patientId);
        if(patient == null) return "Patient does nit exist - cannot be deleted";
        patientService.deletePatient(patientId);
        return "Patient deleted successfully";
    }
}
