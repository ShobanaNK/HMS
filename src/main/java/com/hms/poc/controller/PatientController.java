package com.hms.poc.controller;

import com.hms.poc.model.PatientListFilter;
import com.hms.poc.model.PatientProjection;
import com.hms.poc.model.dto.PatientDto;
import com.hms.poc.service.common.HMSSecurityService;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import com.hms.poc.utilities.constants.MessageConstants;
import com.hms.poc.utilities.constants.ViewConstants;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import com.hms.poc.controller.common.HMSController;
import com.hms.poc.service.PatientService;
import com.hms.poc.utilities.Exceptions.AccessException;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.servlet.ModelAndView;

import java.util.List;

@Controller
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

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ModelAndView getAllPatients(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "1") int totalPages,
            @RequestParam(defaultValue = "list") String action,
            @RequestParam(defaultValue = "false") Boolean includeDeleted,
            @RequestParam(defaultValue = "") String namePattern,
            @RequestParam(defaultValue = "") String gender,
            @RequestParam(defaultValue = "") String aadharIdPattern
    ) {

        boolean isAuthorised = hmsSecurityService.isAuthorised("Test","VIEW_ALL_PATIENTS");
        if (!isAuthorised) throw new AccessException("VIEW_ALL_PATIENTS");
        PatientListFilter patientListFilter;
        if (action.equals("next")) {
            patientListFilter = new PatientListFilter(includeDeleted, namePattern, gender, aadharIdPattern, page + 1, size, totalPages);
        } else if (action.equals("previous")) {
            patientListFilter = new PatientListFilter(includeDeleted, namePattern, gender, aadharIdPattern, page - 1, size, totalPages);
        } else {
            int totalPatients = patientService.getPatientsCount(includeDeleted, namePattern, gender, aadharIdPattern);
            totalPages = (int) Math.ceil((double) totalPatients / size);
            patientListFilter = new PatientListFilter(includeDeleted, namePattern, gender, aadharIdPattern, page, size, totalPages);
        }

        logger.info("Getting all patients...");
        List<PatientProjection> patientProjectionList= patientService.getPatients(patientListFilter.page(), size,
                                                            includeDeleted,
                                                            namePattern,
                                                            gender,
                                                            aadharIdPattern);
        logger.info(patientProjectionList.toString());

        boolean hasNextPage = patientProjectionList.size() == size;
        ModelAndView mav = new ModelAndView();
        logger.info(patientListFilter.toString());
        mav.addObject("patientListFilter", patientListFilter);
        mav.addObject("patientList", patientProjectionList);
        mav.setViewName(ViewConstants.PATIENT_LIST_VIEW.getDescription());

        return mav;
    }

    @GetMapping("/{patientId}")
    public ModelAndView getPatient(
            @PathVariable Long patientId) {
        PatientDto patientDto = patientService.getPatientById(patientId);
        logger.info(patientDto.toString());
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
    @PostMapping("/{patientId}")
    @ResponseStatus(HttpStatus.OK)
    public ModelAndView updatePatient(
            @PathVariable Long patientId,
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

    @DeleteMapping("/{patientId}")
    @ResponseStatus(HttpStatus.OK)
    public ModelAndView deletePatient(
            @PathVariable Long patientId) {
        ModelAndView mav = new ModelAndView();
        if (patientService.deletePatient(patientId) > 0) {
            mav.addObject("message", MessageConstants.PATIENT_DELETION_SUCCESSFUL.getDescription());
        } else {
            mav.addObject("message", MessageConstants.PATIENT_DELETION_FAILED.getDescription());
        }
        mav.addObject("isUpdate", true);
        PatientDto patientDto = patientService.getPatientById(patientId);
        mav.addObject("patient", patientDto);
        mav.setViewName(ViewConstants.PATIENT_DETAIL_VIEW.getDescription());
        return mav;
    }

    @GetMapping("/addPatientForm")
    public ModelAndView addPatientForm() {
        ModelAndView mav = new ModelAndView();
        mav.addObject("isUpdate", false);
        mav.setViewName(ViewConstants.PATIENT_DETAIL_VIEW.getDescription());
        return mav;
    }
}

