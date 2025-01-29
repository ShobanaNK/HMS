package com.hms.poc.utilities.Exceptions;

import com.hms.poc.utilities.HMSException;

public class StorageException extends HMSException {
    private final String user = "Test";
    private static final String CATEGORY = "STORAGE_EXCEPTION";
    private final String msg;
    public StorageException(String msg) {
        super(CATEGORY);
        this.msg = msg;
        System.out.printf("Exception while handling storage - %s - by %s%n", msg, user);
    }

    public String getHMSMessageString(){
        return String.format("For User '%s' - '%s'.", user, msg);
    }
}
