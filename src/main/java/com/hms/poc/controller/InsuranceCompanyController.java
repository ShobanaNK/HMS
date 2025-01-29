package com.hms.poc.controller;


import com.hms.poc.controller.common.HMSController;
import com.hms.poc.model.InsuranceCompany;
import com.hms.poc.service.common.HMSSecurityService;
import com.hms.poc.service.InsuranceCompanyService;
import com.hms.poc.utilities.Exceptions.AccessException;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import com.hms.poc.utilities.constants.MessageConstants;
import com.hms.poc.utilities.constants.ViewConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.ModelAndView;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.net.URI;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/insuranceCompanies")
public class InsuranceCompanyController extends HMSController {
    private final InsuranceCompanyService insuranceCompanyService;
    private final HMSSecurityService hmsSecurityService;
    private final Logger logger = LoggerFactory.getLogger(InsuranceCompanyController.class);

    public InsuranceCompanyController(InsuranceCompanyService InsuranceCompanyService, HMSSecurityService hmsSecurityService) {
        logger.info("Patient controller invoked...");
        this.insuranceCompanyService = InsuranceCompanyService;
        this.hmsSecurityService = hmsSecurityService;
    }

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public ModelAndView getInsuranceCompanies() {
        boolean isAuthorised = hmsSecurityService.isAuthorised("Test","VIEW_ALL_INSCMP");
        if (!isAuthorised) throw new AccessException("VIEW_ALL_INSCMP");
        List<InsuranceCompany> insCmpList= insuranceCompanyService.getInsuranceCompanies();
        logger.info("Getting all insurance companies...");

        ModelAndView mav = new ModelAndView();
        mav.addObject("insCmpList", insCmpList);
        mav.setViewName(ViewConstants.MANAGE_INSCMP.getDescription());

        return mav;
    }
/*
    @GetMapping("/{insCmpId}")
    @ResponseStatus(HttpStatus.OK)
    public ModelAndView getInsuranceCompany(
            @PathVariable Long insCmpId) {
        InsuranceCompany company = insuranceCompanyService.getInsuranceCompanyById(insCmpId);
        ModelAndView mav = new ModelAndView();
        mav.addObject("insCmp", company);
        mav.addObject("isUpdate", true);
        mav.setViewName("INSERT view name  from jte/templates");

        return mav;
    }*/

    @GetMapping("/addCompanyForm")
    public ModelAndView addCompanyForm() {
        ModelAndView mav = new ModelAndView();
        mav.setViewName(ViewConstants.ADD_INSCMP.getDescription());
        return mav;
    }

    @PostMapping("/quickAdd")
    public ModelAndView quickAddInsuranceCompany(@RequestBody Map<String, String> payload) {
        String name = payload.get("name");

        InsuranceCompany insuranceCompany = new InsuranceCompany(name);
        InsuranceCompany newInsCmp = insuranceCompanyService.addInsuranceCompany(insuranceCompany);
        List<InsuranceCompany> insuranceCompanies = insuranceCompanyService.getInsuranceCompanies();
        ModelAndView mav = new ModelAndView();
        mav.addObject("companyId", newInsCmp.id());
        mav.addObject("message", newInsCmp.name() + " " + MessageConstants.INSCMP_ADD_SUCCESSFUL.getDescription());
        mav.addObject("InsuranceCompanies", insuranceCompanies);
        mav.setViewName(ViewConstants.INSCMP_SELECT_VIEW.getDescription());
        return mav;
    }

    @PostMapping
    public String addInsuranceCompany(@RequestBody InsuranceCompany insuranceCompany, RedirectAttributes redirectAttributes) {
        InsuranceCompany newInsCmp = insuranceCompanyService.addInsuranceCompany(insuranceCompany);
        redirectAttributes.addFlashAttribute("message", newInsCmp.name() + " " + MessageConstants.INSCMP_ADD_SUCCESSFUL.getDescription());
        return "redirect:/insuranceCompanies";
    }


    @PostMapping("/{insCmpId}")
    public String updateInsuranceCompany(
            @PathVariable Long insCmpId,
            @RequestBody InsuranceCompany insCmp,
            RedirectAttributes redirectAttributes) {
        String msg = null;
        try {
            InsuranceCompany updatedInsCmp = insuranceCompanyService.updateInsuranceCompany(insCmpId, insCmp);
            msg = updatedInsCmp.name() + " " + MessageConstants.INSCMP_UPDATE_SUCCESSFUL.getDescription();
        } catch (OperationNotPermitted ex) {
            msg = insCmp.name() + " " + ex.getHMSMessageString();
        } catch (Exception ex) {
            msg = insCmp.name() + " " + MessageConstants.INSCMP_UPDATE_FAILED.getDescription();
        }

        redirectAttributes.addFlashAttribute("message", msg);
        return "redirect:/insuranceCompanies";
    }

    @DeleteMapping("/{insCmpId}")
    public ResponseEntity<Void> deleteInsuranceCompany(
            @PathVariable Long insCmpId,
            RedirectAttributes redirectAttributes) {
        String msg = null;
        try {
            insuranceCompanyService.deleteInsuranceCompany(insCmpId);
            msg = MessageConstants.INSCMP_DELETION_SUCCESSFUL.getDescription() + "(" + insCmpId + ")";
        }catch (Exception ex) {
            msg = MessageConstants.INSCMP_DELETION_FAILED.getDescription() + "(" + insCmpId + ")";
        }

        redirectAttributes.addFlashAttribute("message", msg);

        HttpHeaders headers = new HttpHeaders();
        headers.setLocation(URI.create("/insuranceCompanies"));  // Redirect to GET endpoint
        return ResponseEntity.status(HttpStatus.SEE_OTHER) // 303 See Other
                .headers(headers)
                .build();
    }
}
