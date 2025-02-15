package com.hms.poc.utilities.Exceptions;

import com.hms.poc.utilities.HMSException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
public class InternalServerException extends HMSException {
    private static final String CATEGORY = "HMS_INTERNAL_SERVER_ERROR";
    private final String msg;

    public InternalServerException(String msg) {
        super(CATEGORY);
        this.msg = msg;
    }

    public String getHMSMessageString(){
        return String.format("Duplicate: - '%s'.", msg);
    }
}

