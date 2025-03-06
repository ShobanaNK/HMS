package com.hms.poc.controller;

import com.hms.poc.controller.common.HMSController;
import com.hms.poc.model.UIPage;
import com.hms.poc.utilities.constants.ViewConstants;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

@RestController
@RequestMapping("/")
public class LoginController extends HMSController
{
    @GetMapping
    public ModelAndView home() {
        ModelAndView mav = new ModelAndView();
        UIPage page = new UIPage("HMS Home", "Home page of HMS Application");
        mav.addObject("page", page);
        mav.setViewName(ViewConstants.INDEX.getDescription());
        return mav;
    }

    @GetMapping("/loadPatientFilters")
    public ModelAndView loadPatientFilters() {
        ModelAndView mav = new ModelAndView();
        mav.setViewName(ViewConstants.SEARCH_PATIENT.getDescription());
        return mav;
    }
}
