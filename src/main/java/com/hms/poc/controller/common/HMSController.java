package com.hms.poc.controller.common;

import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.ModelAndView;

import com.hms.poc.utilities.HMSException;

import jakarta.servlet.http.HttpServletRequest;

public class HMSController {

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
            mav.addObject("error", "Something went wrong!. Kindly check with admin with below details.");
            mav.addObject("details", ex.getHMSMessageString());
            mav.setViewName("error/HMSAppError.html");
        } else {
            mav.setViewName("error.html");
        }
        return mav;
    }


}
