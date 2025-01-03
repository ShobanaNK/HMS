package com.hms.poc.utilities.Exceptions;

import com.hms.poc.utilities.HMSException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.BAD_REQUEST)
public class HMSBadParams extends HMSException {
    private static final String CATEGORY = "BAD_REQUEST";
    private final String msg;

    public HMSBadParams(String msg) {
        super(CATEGORY);
        this.msg = msg;
    }

    public String getHMSMessageString(){
        return String.format("Bad Request. Check request params - '%s'.", msg);
    }
}
