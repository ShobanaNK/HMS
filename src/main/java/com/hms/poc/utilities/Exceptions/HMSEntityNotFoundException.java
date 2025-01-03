package com.hms.poc.utilities.Exceptions;

import com.hms.poc.utilities.HMSException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.NOT_FOUND)
public class HMSEntityNotFoundException extends HMSException {
    private static final String CATEGORY = "MISSING_ENTITY";
    private final String msg;

    public HMSEntityNotFoundException(String msg) {
        super(CATEGORY);
        this.msg = msg;
    }

    public String getHMSMessageString(){
        return String.format("Entity Not Found - '%s'.", msg);
    }
}
