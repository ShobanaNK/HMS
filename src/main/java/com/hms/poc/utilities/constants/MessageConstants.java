package com.hms.poc.utilities.constants;

public enum MessageConstants {
    ADD_PATIENT_WITH_ID("Patient Id should be null - Please use Update instead of add to edit an existing patient"),
    PATIENT_DELETION_SUCCESSFUL("Patient deleted successfully."),
    PATIENT_UPDATE_SUCCESSFUL("Patient updated successfully."),
    PATIENT_ADD_SUCCESSFUL("Patient successfully created."),
    PATIENT_DELETION_FAILED("Patient cannot be deleted."),
    PATIENT_ID_MISMATCH_REQUEST("Input patient Id does not match the patient entity Id."),
    PATIENT_ALREADY_DELETED_UPDATE("Patient is marked deleted. Cannot update deleted patient."),
    PATIENT_NOT_EXISTS("Patient does not exist."),
    PATIENT_ALREADY_DELETED_DELETE("Patient was already deleted"),


    ADD_INSCMP_WITH_ID("Insurance CCompany Id should be null - Please use Update instead of add to edit an existing company details."),
    INSCMP_DELETION_SUCCESSFUL("Insurance CCompany deleted successfully."),
    INSCMP_UPDATE_SUCCESSFUL("Insurance CCompany updated successfully."),
    INSCMP_UPDATE_FAILED("Insurance Company update failed."),
    INSCMP_ADD_SUCCESSFUL("Insurance CCompany successfully created."),
    INSCMP_DELETION_FAILED("Insurance CCompany cannot be deleted."),
    INSCMP_ID_MISMATCH_REQUEST("Input Insurance Company Id does not match the Insurance Company entity Id."),
    INSCMP_ALREADY_DELETED_UPDATE("Insurance Company is marked deleted. Cannot update deleted Insurance CCompany."),
    INSCMP_NOT_EXISTS("Insurance Company does not exist."),
    INSCMP_ALREADY_DELETED_DELETE("Insurance Company was already deleted"),


    PATIENT_INS_DELETION_SUCCESSFUL("Patient insurance deleted successfully."),
    PATIENT_INS_UPDATE_SUCCESSFUL("Patient insurance updated successfully."),
    PATIENT_INS_UPDATE_FAILED("Patient insurance update failed."),
    PATIENT_INS_ADD_SUCCESSFUL("Patient insurance successfully created."),
    PATIENT_INS_DELETION_FAILED("Patient insurance cannot be deleted."),
    PATIENT_INS_ID_MISMATCH_REQUEST("Input patient insurance Id does not match the patient insurance entity Id."),
    PATIENT_INS_ALREADY_DELETED_UPDATE("Patient insurance is marked deleted. Cannot update deleted patient insurance."),
    PATIENT_INS_NOT_EXISTS("Patient insurance does not exist."),
    PATIENT_INS_ALREADY_DELETED_DELETE("Patient insurance was already deleted");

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
