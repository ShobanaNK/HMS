package com.hms.poc.controller.common;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import com.hms.poc.controller.PatientController;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;
import springfox.documentation.annotations.ApiIgnore;


@Controller
@ApiIgnore
public class HMSErrorController implements ErrorController{

    private Logger logger = LoggerFactory.getLogger(HMSErrorController.class);

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request){
        //System.err.println("inside hande error");
        logger.error("inside hande error");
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

}
