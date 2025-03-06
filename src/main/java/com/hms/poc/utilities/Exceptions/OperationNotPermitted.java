package com.hms.poc.utilities.Exceptions;

import com.hms.poc.utilities.HMSException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.FORBIDDEN)
public class OperationNotPermitted extends HMSException {
    private final String user = "Test";
    private static final String CATEGORY = "ILLEGAL_OPERATION";
    private final String msg;
    public OperationNotPermitted(String msg) {
        super(CATEGORY);
        this.msg = msg;
        System.out.printf("Illegal Operation - %s - by %s%n", msg, user);
    }

    public String getHMSMessageString(){
        return String.format("For User '%s' - '%s'.", user, msg);
    }
}
