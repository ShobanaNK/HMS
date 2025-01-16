package com.hms.poc.controller;

import com.hms.poc.controller.common.HMSController;
import com.hms.poc.model.UIPage;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.ModelAndView;

@OpenAPIDefinition(
        info = @Info(
                title = "Patient Management API",
                description = "This is the API documentation for the Patient Management System.",
                version = "v1.0"
        ))
@RestController
@RequestMapping("/")
public class LoginController extends HMSController
{
    @GetMapping
    public ModelAndView home() {
        ModelAndView mav = new ModelAndView();
        UIPage page = new UIPage("HMS Home", "Home page of HMS Application");
        mav.addObject("page", page);
        mav.setViewName("index");
        return mav;
    }
}
