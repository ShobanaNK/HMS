package com.hms.poc.utilities;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public abstract class HMSException extends RuntimeException{

    private final String exceptionCategory;

    private final Logger logger = LoggerFactory.getLogger(HMSException.class);

    public HMSException(String exceptionCategory) {
        this.exceptionCategory = exceptionCategory;
        System.err.printf("HMS Exception of catgeory %s occurred.%n", exceptionCategory);
        logger.error(String.format("HMS Exception of catgeory %s occurred.", exceptionCategory));
    }

    public String getExceptionCategory() {
        return this.exceptionCategory;
    }

    public abstract String getHMSMessageString();
}
