package com.hms.poc.controller;

import com.hms.poc.controller.common.HMSController;
import com.hms.poc.model.InsuranceCompany;
import com.hms.poc.model.PatientInsurance;
import com.hms.poc.service.HMSSecurityService;
import com.hms.poc.service.InsuranceCompanyService;
import com.hms.poc.service.PatientInsuranceService;
import com.hms.poc.utilities.Exceptions.AccessException;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import com.hms.poc.utilities.MessageConstants;
import com.hms.poc.utilities.ViewConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;
import java.util.List;

@Controller
@RequestMapping("/patients/{patientId}/patientInsurances")
public class PatientInsuranceController extends HMSController {
    private final PatientInsuranceService patientInsuranceService;
    private final HMSSecurityService hmsSecurityService;
    private final Logger logger = LoggerFactory.getLogger(PatientInsuranceController.class);

    @Autowired
    private final InsuranceCompanyService insuranceCompanyService;

    public PatientInsuranceController(PatientInsuranceService patientInsuranceService, HMSSecurityService hmsSecurityService, InsuranceCompanyService insuranceCompanyService) {
        this.insuranceCompanyService = insuranceCompanyService;
        logger.info("PatientInsuranceController controller invoked...");
        this.patientInsuranceService = patientInsuranceService;
        this.hmsSecurityService = hmsSecurityService;
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ModelAndView getPatientInsurances(
            @PathVariable Long patientId,
            @RequestParam(defaultValue = "false") Boolean includeDeleted
    ) {

        boolean isAuthorised = hmsSecurityService.isAuthorised("Test","VIEW_PATIENT_INS");
        if (!isAuthorised) throw new AccessException("VIEW_PATIENT_INS");
        List<PatientInsurance> patientInsuranceList= patientInsuranceService.getPatientInsurances(patientId, includeDeleted);
        logger.info("Getting all insurances...");

        List<InsuranceCompany> insuranceCompanies= insuranceCompanyService.getInsuranceCompanies();

        ModelAndView mav = new ModelAndView();
        mav.addObject("patientInsList", patientInsuranceList);
        mav.addObject("InsuranceCompanies", insuranceCompanies);
        mav.setViewName(ViewConstants.MANAGE_PATIENT_INS.getDescription());

        return mav;
    }

    @GetMapping("/{insuranceId}")
    public ModelAndView getPatientInsurance(
            @PathVariable Long patientId,
            @PathVariable Long insuranceId) {
        PatientInsurance patientInsurance = patientInsuranceService.getpatientInsuranceById(insuranceId);
        List<InsuranceCompany> insuranceCompanies= insuranceCompanyService.getInsuranceCompanies();
        ModelAndView mav = new ModelAndView();
        mav.addObject("patientInsurance", patientInsurance);
        mav.addObject("isUpdate", true);
        mav.addObject("InsuranceCompanies", insuranceCompanies);
        mav.addObject("patientId", patientId);
        mav.setViewName(ViewConstants.PATIENT_INSURANCE_VIEW.getDescription());
        return mav;
    }


    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public String addPatientInsurance(
            @PathVariable Long patientId,
            @RequestBody PatientInsurance patientInsurance,
            RedirectAttributes redirectAttributes) {
        PatientInsurance updatedPatientInsurance = patientInsuranceService.addPatientInsurance(patientId, patientInsurance);
        redirectAttributes.addFlashAttribute("message", MessageConstants.PATIENT_INS_ADD_SUCCESSFUL.getDescription() + "(Policy Number:" + patientInsurance.policyNumber() + ")");
        return "redirect://patients/" + patientId +"/patientInsurances";
    }


    @PostMapping("/{insuranceId}")
    @ResponseStatus(HttpStatus.OK)
    public String updatePatientInsurance(
            @PathVariable Long patientId,
            @PathVariable Long insuranceId,
            @RequestBody PatientInsurance patientInsurance,
            RedirectAttributes redirectAttributes) {
        String msg = null;
        ModelAndView mav = new ModelAndView();
        try {
            PatientInsurance updatedPatientInsurance = patientInsuranceService.updatePatientInsurance(insuranceId, patientInsurance);
            mav.addObject("patientInsurance", updatedPatientInsurance);
            msg = MessageConstants.PATIENT_INS_UPDATE_SUCCESSFUL.getDescription() + "(Policy Number:" + patientInsurance.policyNumber() + ")";
        }catch (OperationNotPermitted ex) {
            msg = ex.getHMSMessageString() + "(Policy Number:" + patientInsurance.policyNumber() + ")";
        } catch (Exception ex) {
            msg = MessageConstants.PATIENT_INS_UPDATE_FAILED.getDescription() + "(Policy Number:" + patientInsurance.policyNumber() + ")";
        }
        redirectAttributes.addFlashAttribute("message", msg);
        return "redirect://patients/" + patientId +"/patientInsurances";
    }

    @DeleteMapping("/{insuranceId}")
    @ResponseStatus(HttpStatus.OK)
    public ResponseEntity<Void> deletePatientInsurance(
            @PathVariable Long patientId,
            @PathVariable Long insuranceId,
            @RequestBody PatientInsurance patientInsurance,
            RedirectAttributes redirectAttributes) {
        String msg = null;
        try {
            patientInsuranceService.deletePatientInsurance(insuranceId);
            msg = MessageConstants.PATIENT_INS_DELETION_SUCCESSFUL.getDescription() + "(Policy Number:" + patientInsurance.policyNumber() + ")";
        }catch (Exception ex) {
            msg = MessageConstants.PATIENT_INS_DELETION_FAILED.getDescription() + "(Policy Number:" + patientInsurance.policyNumber() + ")";
        }

        redirectAttributes.addFlashAttribute("message", msg);

        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create("/patients/" + patientId +"/patientInsurances"));  // Redirect to GET endpoint
        return ResponseEntity.status(HttpStatus.SEE_OTHER) // 303 See Other
                .headers(headers)
                .build();
    }

    @GetMapping("/addPatientInsuranceForm")
    public ModelAndView addPatientInsuranceForm(
            @PathVariable Long patientId) {
        List<InsuranceCompany> insuranceCompanies = insuranceCompanyService.getInsuranceCompanies();
        ModelAndView mav = new ModelAndView();
        mav.addObject("isUpdate", false);
        mav.addObject("InsuranceCompanies", insuranceCompanies);
        mav.addObject("patientId", patientId);
        mav.setViewName(ViewConstants.PATIENT_INSURANCE_VIEW.getDescription());
        return mav;
    }
}
