package com.hms.poc.utilities.Exceptions;

import com.hms.poc.utilities.HMSException;

public class AccessException extends HMSException{
    private final String user = "Test";
    private static final String CATEGORY = "ACCESS EXCEPTION";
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
