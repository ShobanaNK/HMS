package com.hms.poc.controller.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import com.hms.poc.utilities.HMSException;

import jakarta.servlet.http.HttpServletRequest;

public class HMSController {

    private Logger logger = LoggerFactory.getLogger(HMSController.class);
    /**
     * Handles all Exceptions defined in the application.
     * @param req
     * @param ex
     * @return
     */
    @ExceptionHandler(HMSException.class)
    public ModelAndView handleApplicationError(HttpServletRequest req, HMSException ex) {

        ModelAndView mav = new ModelAndView();
        if (ex instanceof HMSException) {
            logger.error("Something went wrong!");
            mav.addObject("error", "Something went wrong!. Kindly check with admin with below details.");
            mav.addObject("details", ex.getHMSMessageString());
            mav.setViewName("error/HMSAppError.html");
        } else {
            mav.setViewName("error.html");
        }
        return mav;
    }


}
