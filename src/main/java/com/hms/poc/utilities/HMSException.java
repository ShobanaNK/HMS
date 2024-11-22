package com.hms.poc.utilities;

public abstract class HMSException extends RuntimeException{

    private String exceptionCategory;

    public HMSException(String exceptionCategory) {
        this.exceptionCategory = exceptionCategory;
        System.err.println(String.format("HMS Exception of catgeory %s occurred.", exceptionCategory));
    }

    public abstract String getHMSMessageString();
}
