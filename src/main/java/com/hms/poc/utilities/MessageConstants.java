package com.hms.poc.utilities;

public enum MessageConstants {
    ADD_PATIENT_WITH_ID("Patient Id should be null - Please use Update instead of add to edit an existing patient"),
    PATIENT_DELETION_SUCCESSFUL("Patient deleted successfully."),
    PATIENT_UPDATE_SUCCESSFUL("Patient updated successfully."),
    PATIENT_ADD_SUCCESSFUL("Patient successfully created."),
    PATIENT_DELETION_FAILED("Patient cannot be deleted."),
    PATIENT_ID_MISMATCH_REQUEST("Input patient Id does not match the patient entity Id."),
    PATIENT_ALREADY_DELETED_UPDATE("Patient is marked deleted. Cannot update deleted patient."),
    PATIENT_NOT_EXISTS("Patient does not exist."),
    PATIENT_ALREADY_DELETED_DELETE("Patient was already deleted");

    private final String description;

    // Constructor to associate description with each enum constant
    MessageConstants(String description) {
        this.description = description;
    }

    // Method to get the description
    public String getDescription() {
        return description;
    }
}
