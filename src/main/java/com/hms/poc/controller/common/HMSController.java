package com.hms.poc.controller.common;

import com.hms.poc.model.UIPage;
import com.hms.poc.utilities.constants.ViewConstants;
import jakarta.servlet.http.HttpServletResponse;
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
   // @ResponseStatus(value = HttpStatus.FORBIDDEN)
    public ModelAndView handleApplicationError(HttpServletRequest req, HttpServletResponse res, HMSException ex) {

        HttpStatus status = resolveResponseStatus(ex);
        res.setStatus(status.value());

        UIPage page = new UIPage("Error", "Error while processing");
        ModelAndView mav = new ModelAndView();
        logger.error("Something went wrong!");
        mav.addObject("error", "Something went wrong!. Kindly check with admin with below details if you are not able to resolve by yourself.");
        mav.addObject("details", ex.getHMSMessageString());
        mav.addObject("page", page);
        mav.setViewName(ViewConstants.HMS_ERR_PAGE.getDescription());
        return mav;
    }

    protected HttpStatus resolveResponseStatus(HMSException ex) {
        // Check if the exception has the @ResponseStatus annotation
        ResponseStatus annotation = ex.getClass().getAnnotation(ResponseStatus.class);
        if (annotation != null) {
            return annotation.value();
        }
        // Default to INTERNAL_SERVER_ERROR if no annotation is present
        return HttpStatus.INTERNAL_SERVER_ERROR;
    }

}
