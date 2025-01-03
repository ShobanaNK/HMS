package com.hms.poc.controller;

import com.hms.poc.model.dto.PatientDto;
import com.hms.poc.service.HMSSecurityService;
import com.hms.poc.utilities.Exceptions.HMSBadParams;
import com.hms.poc.utilities.MessageConstants;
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
    @ResponseStatus(HttpStatus.OK)
    public Iterable<PatientDto> getAllPatients( @RequestParam(defaultValue = "true") Boolean includeDeleted) {

        boolean isAuthorised = hmsSecurityService.isAuthorised("Test","VIEW_ALL_PATIENTS");
        if (!isAuthorised) throw new AccessException("VIEW_ALL_PATIENTS");

        logger.info("Getting all patients...");
        return patientService.getPatients(includeDeleted);
    }

    @Operation(summary = "Get a patient", description = "Gets the patient info corresponding to given id. If the patient is deleted, isDeleted will be marked true. ")
    @GetMapping("/{patientId}")
    public ResponseEntity<PatientDto> getPatient(
            @Parameter(description = "ID of the patient to be retrieved", required = true) @PathVariable Long patientId) {
        PatientDto patientDto = patientService.getPatientById(patientId);

        if (patientDto != null) {
            return ResponseEntity.ok(patientDto);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        }
    }

    /**
     * Adds new patient. Patient.id should be set to null.
     *
     * @param patient to add
     * @return new Patient with its newly created id which should be used for further updates.
     */
    @Operation(summary = "Add Patient", description = "Adds new patient. id should be set to null.")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientDto addPatient(@RequestBody PatientDto patient) {
        if (patient.id().isPresent()) {
            throw new HMSBadParams(MessageConstants.ADD_PATIENT_WITH_ID.getDescription());
            //httpStatus = HttpStatus.BAD_REQUEST;
            //failureMsg = "Patient Id should be null - Please use Update instead of add to edit an existing patient";
        } else {
            PatientDto newPatient = patientService.addPatient(patient);
            return newPatient;
        }
    }

    /**
     * Updates patient by its id. Id cannot be null or 0.
     * @patientId Id of the patient to be updated.
     * @param patient Patient to be updated
     * @return updated Patient data.
     */
    @Operation(summary = "Update Patient", description = "Updates the patient info corresponding to given id. Partial update supported. If the patient is marked Deleted in the system, the patient cannot be updated. isDeleted flag cannot be updated")
    @PutMapping("/{patientId}")
    @ResponseStatus(HttpStatus.OK)
    public PatientDto updatePatient(
            @Parameter(description = "ID of the patient to be retrieved", required = true) @PathVariable Long patientId,
            @RequestBody PatientDto patient) {
        return patientService.updatePatient(patientId, patient);
    }

    @Operation(summary = "Delete Patient", description = "Deletes the patient info corresponding to given id. Marks the patient as deleted inside the system. No further operations are permitted on the patient.")
    @DeleteMapping("/{patientId}")
    @ResponseStatus(HttpStatus.OK)
    public String deletePatient(
            @Parameter(description = "ID of the patient to be deleted", required = true) @PathVariable Long patientId) {
        if (patientService.deletePatient(patientId) > 0) {
            return MessageConstants.PATIENT_DELETION_SUCCESSFUL.getDescription();
        }
        return MessageConstants.PATIENT_DELETION_FAILED.getDescription(); // Ideally should be reaching here.
    }
}
