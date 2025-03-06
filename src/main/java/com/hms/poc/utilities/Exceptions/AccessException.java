package com.hms.poc.utilities.Exceptions;

import com.hms.poc.utilities.HMSException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.UNAUTHORIZED)
public class AccessException extends HMSException{
    private final String user = "Test";
    private static final String CATEGORY = "ACCESS_EXCEPTION";
    private final String target;
    public AccessException(String target) {
        super(CATEGORY);
        this.target = target;
        System.out.printf("Improper access exception while accessing target %s by %s%n", target, user);
    }

    public String getHMSMessageString(){
        return String.format("User '%s' do not have permission to access '%s'.", user, target);
    }
}
