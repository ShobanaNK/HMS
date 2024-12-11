package com.hms.poc.controller;

import com.hms.poc.model.dto.PatientDto;
import com.hms.poc.service.HMSSecurityService;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.web.bind.annotation.*;

import com.hms.poc.controller.common.HMSController;
import com.hms.poc.service.PatientService;
import com.hms.poc.utilities.Exceptions.AccessException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@OpenAPIDefinition(
        info = @Info(
                title = "Patient Management API",
                description = "This is the API documentation for the Patient Management System.",
                version = "v1.0"
        ))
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

    @Operation(summary = "Get All Patient", description = "Gets all patients info. Deleted patients will be flagged isDeleted = true.")
    @GetMapping
    public Iterable<PatientDto> getAllPatients() {

        boolean isAuthorised = hmsSecurityService.isAuthorised("Test","VIEW_ALL_PATIENTS");
        if (!isAuthorised) throw new AccessException("VIEW_ALL_PATIENTS");

        logger.info("Getting all patients...");
        return patientService.getPatients();
    }

    @Operation(summary = "Get a patient", description = "Gets the patient info corresponding to given id. If the patient is deleted, isDeleted will be marked true. ")
    @GetMapping("/{patientId}")
    public PatientDto getPatient(
            @Parameter(description = "ID of the patient to be retrieved", required = true) @PathVariable Long patientId) {
        PatientDto patientDto = patientService.getPatientById(patientId);
        if(patientDto == null) {
            throw new OperationNotPermitted("Patient not found");
        }
        return patientDto;
    }

    /**
     * Adds new patient. Patient.id should be set to null.
     * @param patient to add
     * @return new Patient with its newly created id which should be used for further updates.
     */
    @Operation(summary = "Add Patient", description = "Adds new patient. id should be set to null.")
    @PostMapping
    public PatientDto addPatient(PatientDto patient) {
        if (patient.getId() != null) throw new OperationNotPermitted("Patient Id should be null - Please use Update instead of add to edit an existing patient");
        return patientService.createPatient(patient);
    }

    /**
     * Updates patient by its id. Id cannot be null or 0.
     * @param patient Patient to be updated
     * @return updated Patient data.
     */
    @Operation(summary = "Update Patient", description = "Updates the patient info corresponding to given id. Partial update supported. If the patient is marked Deleted in the system, the patient cannot be updated. isDeleted flag cannot be updated")
    @PutMapping
    public PatientDto updatePatient(PatientDto patient) {
        if (patient.getId() == null || patient.getId() == 0) throw new OperationNotPermitted("Patient Id not provided - Please use add instead of update");
        return patientService.updatePatient(patient);
    }

    @Operation(summary = "Delete Patient", description = "Deletes the patient info corresponding to given id. Marks the patient as deleted inside the system. No further operations are permitted on the patient.")
    @DeleteMapping
    public String deletePatient(Long patientId) {
        // TODO - should move these validations to one place.. preferably Service layer.
        // For Update, it is in the service layer
        PatientDto patient = patientService.getPatientById(patientId);
        if(patient == null) throw new OperationNotPermitted("Patient does not exist");
        if (patient.getIsDeleted()) return "Patient was already deleted.";
        patientService.deletePatient(patientId);
        return "Patient deleted successfully";
    }
}
