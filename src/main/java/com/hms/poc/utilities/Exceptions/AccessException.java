package com.hms.poc.utilities.Exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

import com.hms.poc.utilities.HMSException;

@ResponseStatus(value = HttpStatus.FORBIDDEN, reason="Do not have permission")
public class AccessException extends HMSException{
    private final String user = "Test";
    private static final String CATEGORY = "ACCESSEXCEPTION";
    private final String target;
    public AccessException(String target) {
        super(CATEGORY);
        this.target = target;
        System.out.println(String.format("Improper access exception while accessing target %s", target));
    }

    public String getHMSMessageString(){
        return String.format("User '%s' do not have permission to access '%s'.", user, target);
    }
}
