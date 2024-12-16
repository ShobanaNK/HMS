package com.hms.poc.controller.common;

import com.hms.poc.model.UIPage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.servlet.ModelAndView;

import com.hms.poc.utilities.HMSException;

import jakarta.servlet.http.HttpServletRequest;

public class HMSController {

    private final Logger logger = LoggerFactory.getLogger(HMSController.class);
    /**
     * Handles all Exceptions defined in the application.
     * @param req incoming request
     * @param ex thrown exception
     * @return ModelAndView
     */
    @ExceptionHandler(HMSException.class)
    @ResponseStatus(value = HttpStatus.FORBIDDEN)
    public ModelAndView handleApplicationError(HttpServletRequest req, HMSException ex) {

        UIPage page = new UIPage("Application Error", "Error thrown in the application");
        ModelAndView mav = new ModelAndView();
        logger.error("Something went wrong!");
        mav.addObject("error", "Something went wrong!. Kindly check with admin with below details.");
        mav.addObject("details", ex.getHMSMessageString());
        mav.addObject("page", page);
        mav.setViewName("HMSAppError");
        return mav;
    }


}
