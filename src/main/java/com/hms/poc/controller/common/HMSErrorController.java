package com.hms.poc.controller.common;

import com.hms.poc.utilities.constants.ViewConstants;
import io.swagger.v3.oas.annotations.Hidden;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.web.servlet.error.ErrorController;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.RequestMapping;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServletRequest;


@Controller
@Hidden
public class HMSErrorController implements ErrorController{

    private Logger logger = LoggerFactory.getLogger(HMSErrorController.class);

    @RequestMapping("/error")
    public String handleError(HttpServletRequest request){

        //Throwable exception = (Throwable) request.getAttribute(RequestDispatcher.ERROR_EXCEPTION);
        //logger.info(exception.getMessage());
        logger.error("inside hande error");
        Object status = request.getAttribute(RequestDispatcher.ERROR_STATUS_CODE);
    
        if (status != null) {
            Integer statusCode = Integer.valueOf(status.toString());
        
            if(statusCode == HttpStatus.NOT_FOUND.value()) {
                return ViewConstants.ERROR_404.getDescription();
            }
            else if(statusCode == HttpStatus.INTERNAL_SERVER_ERROR.value()) {
                return ViewConstants.ERROR_500.getDescription();
            }
        }
        return ViewConstants.ERROR.getDescription();
    }

}
