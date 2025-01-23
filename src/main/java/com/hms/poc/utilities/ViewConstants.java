package com.hms.poc.utilities;

public enum ViewConstants {
    PATIENT_LIST_VIEW("templates/patientsList"),
    PATIENT_DETAIL_VIEW("templates/patient"),
    MANAGE_INSCMP("templates/ManageInsCmp");

    private final String description;

    // Constructor to associate description with each enum constant
    ViewConstants(String description) {
        this.description = description;
    }

    // Method to get the description
    public String getDescription() {
        return description;
    }
}
