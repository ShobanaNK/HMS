package com.hms.poc.controller.common;

import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.servlet.ModelAndView;

import com.hms.poc.utilities.AccessException;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;



@Controller
public class HMSController implements ErrorController{
    @RequestMapping("/error")
    public String handleError(HttpServletRequest request){
        System.err.println("inside hande error");
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
    
        if (status != null) {
            Integer statusCode = Integer.valueOf(status.toString());
        
            if(statusCode == HttpStatus.NOT_FOUND.value()) {
                return "error/404";
            }
            else if(statusCode == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
                return "error/500";
            }
        }
        return "error";
    }

    @ExceptionHandler(Exception.class)
    public ModelAndView handleError(HttpServletRequest req, Exception ex) {

        ModelAndView mav = new ModelAndView();
        if (ex instanceof AccessException) {
            mav.addObject("error", "Permission denied for accessing the page. Kindly check with admin with below details.");
            mav.addObject("details", ex.getMessage());
            mav.setViewName("error/AccessError.html");
        } else {
            mav.setViewName("error.html");
        }
        return mav;
    }

}
