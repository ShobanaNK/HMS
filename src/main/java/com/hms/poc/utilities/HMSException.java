package com.hms.poc.utilities;

public abstract class HMSException extends RuntimeException{

    private final String exceptionCategory;

    public HMSException(String exceptionCategory) {
        this.exceptionCategory = exceptionCategory;
        System.err.printf("HMS Exception of catgeory %s occurred.%n", exceptionCategory);
    }

    public String getExceptionCategory() {
        return this.exceptionCategory;
    }

    public abstract String getHMSMessageString();
}
