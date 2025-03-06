package com.hms.poc.utilities.Exceptions;

import com.hms.poc.utilities.HMSException;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.ResponseStatus;

@ResponseStatus(HttpStatus.ALREADY_REPORTED)
public class OperationAlreadyCompleted extends HMSException {
    private static final String CATEGORY = "OPERATION_ALREADY_COMPLETED";
    private final String msg;

    public OperationAlreadyCompleted(String msg) {
        super(CATEGORY);
        this.msg = msg;
    }

    public String getHMSMessageString(){
        return String.format("Duplicate: - '%s'.", msg);
    }
}
