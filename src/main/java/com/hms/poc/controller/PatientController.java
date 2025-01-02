package com.hms.poc.controller;

import com.hms.poc.model.dto.PatientDto;
import com.hms.poc.service.HMSSecurityService;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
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
    public Iterable<PatientDto> getAllPatients( @RequestParam(defaultValue = "true") Boolean includeDeleted) {

        boolean isAuthorised = hmsSecurityService.isAuthorised("Test","VIEW_ALL_PATIENTS");
        if (!isAuthorised) throw new AccessException("VIEW_ALL_PATIENTS");

        logger.info("Getting all patients...");
        return patientService.getPatients(includeDeleted);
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
     *
     * @param patient to add
     * @return new Patient with its newly created id which should be used for further updates.
     */
    @Operation(summary = "Add Patient", description = "Adds new patient. id should be set to null.")
    @PostMapping
    public ResponseEntity<Object> addPatient(@RequestBody PatientDto patient) {
        String failureMsg;
        HttpStatus httpStatus;
        if (patient.id().isPresent()) {
            httpStatus = HttpStatus.BAD_REQUEST;
            failureMsg = "Patient Id should be null - Please use Update instead of add to edit an existing patient";
        } else {
            PatientDto newPatient = patientService.addOrUpdatePatient(patient);
            if (newPatient != null) {
                // Return HttpStatus.CREATED (201) and the saved patient entity in the body
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body(newPatient);  // The patient entity is returned as the response body
            } else {
                httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
                failureMsg = "Failed creating patient. Contact admin.";
            }
        }
        return ResponseEntity.status(httpStatus)
                .body(failureMsg);  // In case the patient could not be added (or failed validation)
    }

    /**
     * Updates patient by its id. Id cannot be null or 0.
     * @param patient Patient to be updated
     * @return updated Patient data.
     */
    @Operation(summary = "Update Patient", description = "Updates the patient info corresponding to given id. Partial update supported. If the patient is marked Deleted in the system, the patient cannot be updated. isDeleted flag cannot be updated")
    @PutMapping("/{patientId}")
    public PatientDto updatePatient(@RequestBody PatientDto patient) {
        if (patient.id().isEmpty()) throw new OperationNotPermitted("Patient Id not provided - Please use add instead of update is you are trying to add new patient");
        return patientService.addOrUpdatePatient(patient);
    }

    @Operation(summary = "Delete Patient", description = "Deletes the patient info corresponding to given id. Marks the patient as deleted inside the system. No further operations are permitted on the patient.")
    @DeleteMapping("/{patientId}")
    public ResponseEntity<String> deletePatient(
            @Parameter(description = "ID of the patient to be deleted", required = true) @PathVariable Long patientId) {
        String failureMsg;
        HttpStatus httpStatus;

        // Validation
        PatientDto patient = patientService.getPatientById(patientId);
        if (patient == null) {
            httpStatus = HttpStatus.NOT_FOUND;
            failureMsg = "Patient does not exist.";
        } else if (patient.deletedDate().isPresent()) {
            httpStatus = HttpStatus.ALREADY_REPORTED;
            failureMsg = "Patient was already deleted.";
        }

        // Delete
        if (patientService.deletePatient(patientId) > 0) {
            return ResponseEntity.status(HttpStatus.NO_CONTENT)
                    .body("Patient deleted successfully.");
        } else {
            httpStatus = HttpStatus.INTERNAL_SERVER_ERROR;
            failureMsg = "Couldn't delete patient. Contact admin";
        }

        return ResponseEntity.status(httpStatus)
                .body(failureMsg);
    }
}
