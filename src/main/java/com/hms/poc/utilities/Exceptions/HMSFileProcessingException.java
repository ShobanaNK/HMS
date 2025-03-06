package com.hms.poc.utilities.Exceptions;

import com.hms.poc.utilities.HMSException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class HMSFileProcessingException extends HMSException{
    private final String user = "Test";
    private static final String CATEGORY = "FILE_PROCESSING_EXCEPTION";
    private final String target;
    public HMSFileProcessingException(String target) {
        super(CATEGORY);
        this.target = target;
        System.out.printf("Error while processing file %s.", target);
    }

    public String getHMSMessageString(){
        return String.format("Error while processing file %s.", target);
    }
}
