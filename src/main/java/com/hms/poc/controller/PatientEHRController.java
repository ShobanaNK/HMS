package com.hms.poc.controller;

import com.hms.poc.controller.common.HMSController;
import com.hms.poc.model.dto.PatientDto;
import com.hms.poc.service.PatientService;
import com.hms.poc.utilities.constants.ViewConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

@Controller
@RequestMapping("/patients/{patientId}/patientHealthRecords")
public class PatientEHRController extends HMSController {

    private final PatientService patientService;
    private final Logger logger = LoggerFactory.getLogger(PatientEHRController.class);

    public PatientEHRController(PatientService patientService) {
        this.patientService = patientService;
        logger.info("PatientEHRController controller invoked...");
    }


    @GetMapping
    public ModelAndView loadPatientEHRPage(@PathVariable Long patientId) {
        PatientDto patient = patientService.getPatientById(patientId);

        ModelAndView modelAndView = new ModelAndView();
        modelAndView.addObject("patient", patient);
        modelAndView.setViewName(ViewConstants.MANAGE_PATIENT_EHR.getDescription());

        return modelAndView;
    }
}
