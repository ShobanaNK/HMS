package com.hms.poc.controller;

import com.hms.poc.model.PatientProjection;
import com.hms.poc.model.dto.PatientDto;
import com.hms.poc.service.HMSSecurityService;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import com.hms.poc.utilities.MessageConstants;
import com.hms.poc.utilities.ViewConstants;
import io.swagger.v3.oas.annotations.Hidden;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import com.hms.poc.controller.common.HMSController;
import com.hms.poc.service.PatientService;
import com.hms.poc.utilities.Exceptions.AccessException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Tag(name = "Patient", description = "Operations related to patients")
@RestController
@RequestMapping("/patients")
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
    public ModelAndView getAllPatients(
            @RequestParam(defaultValue = "false") Boolean includeDeleted,
            @RequestParam(defaultValue = "") String namePattern,
            @RequestParam(defaultValue = "") String gender,
            @RequestParam(defaultValue = "") String aadharIdPattern
    ) {

        boolean isAuthorised = hmsSecurityService.isAuthorised("Test","VIEW_ALL_PATIENTS");
        if (!isAuthorised) throw new AccessException("VIEW_ALL_PATIENTS");
        List<PatientProjection> patientProjectionList= patientService.getPatients(
                                                            includeDeleted,
                                                            namePattern,
                                                            gender,
                                                            aadharIdPattern);
        logger.info("Getting all patients...");
        logger.info(patientProjectionList.toString());
        ModelAndView mav = new ModelAndView();
        mav.addObject("patientList", patientProjectionList);
        mav.setViewName(ViewConstants.PATIENT_LIST_VIEW.getDescription());

        return mav;
    }

    @Operation(summary = "Get a patient", description = "Gets the patient info corresponding to given id. If the patient is deleted, isDeleted will be marked true. ")
    @GetMapping("/{patientId}")
    public ModelAndView getPatient(
            @Parameter(description = "ID of the patient to be retrieved", required = true) @PathVariable Long patientId) {
        PatientDto patientDto = patientService.getPatientById(patientId);
        ModelAndView mav = new ModelAndView();
        mav.addObject("patient", patientDto);
        mav.addObject("isUpdate", true);
        mav.setViewName(ViewConstants.PATIENT_DETAIL_VIEW.getDescription());
        return mav;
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
    public ModelAndView addPatient(@RequestBody PatientDto patient) {
        PatientDto newPatient = patientService.addPatient(patient);
        ModelAndView mav = new ModelAndView();
        mav.setViewName(ViewConstants.PATIENT_DETAIL_VIEW.getDescription());
        mav.addObject("isUpdate", true);
        mav.addObject("patient", newPatient);
        mav.addObject("message", MessageConstants.PATIENT_ADD_SUCCESSFUL.getDescription());
        return mav;
    }

    /**
     * Updates patient by its id. Id cannot be null or 0.
     * @patientId Id of the patient to be updated.
     * @param patient Patient to be updated
     * @return updated Patient data.
     */
    @Operation(summary = "Update Patient", description = "Updates the patient info corresponding to given id. Partial update supported. If the patient is marked Deleted in the system, the patient cannot be updated. isDeleted flag cannot be updated")
    @PostMapping("/{patientId}")
    @ResponseStatus(HttpStatus.OK)
    public ModelAndView updatePatient(
            @Parameter(description = "ID of the patient to be retrieved", required = true) @PathVariable Long patientId,
            @RequestBody PatientDto patient) {
        ModelAndView mav = new ModelAndView();
        try {
            PatientDto patientDto = patientService.updatePatient(patientId, patient);
            mav.addObject("patient", patientDto);
            mav.addObject("message", MessageConstants.PATIENT_UPDATE_SUCCESSFUL.getDescription());
        } catch (OperationNotPermitted ex) {
            mav.addObject("message", ex.getHMSMessageString());
            mav.addObject("patient", patient);
        }
        mav.addObject("isUpdate", true);
        mav.setViewName(ViewConstants.PATIENT_DETAIL_VIEW.getDescription());
        return mav;
    }

    @Operation(summary = "Delete Patient", description = "Deletes the patient info corresponding to given id. Marks the patient as deleted inside the system. No further operations are permitted on the patient.")
    @DeleteMapping("/{patientId}")
    @ResponseStatus(HttpStatus.OK)
    public ModelAndView deletePatient(
            @Parameter(description = "ID of the patient to be deleted", required = true) @PathVariable Long patientId) {
        ModelAndView mav = new ModelAndView();
        if (patientService.deletePatient(patientId) > 0) {
            mav.addObject("message", MessageConstants.PATIENT_DELETION_SUCCESSFUL.getDescription());
            PatientDto patientDto = patientService.getPatientById(patientId);
            mav.addObject("patient", patientDto);
        } else {
            mav.addObject("message", MessageConstants.PATIENT_DELETION_FAILED.getDescription());
        }
        mav.addObject("isUpdate", true);
        mav.setViewName(ViewConstants.PATIENT_DETAIL_VIEW.getDescription());
        return mav;
    }

    @GetMapping("/addPatientForm")
    @Hidden
    public ModelAndView addPatientForm() {
        ModelAndView mav = new ModelAndView();
        mav.addObject("isUpdate", false);
        mav.setViewName(ViewConstants.PATIENT_DETAIL_VIEW.getDescription());
        return mav;
    }
}

