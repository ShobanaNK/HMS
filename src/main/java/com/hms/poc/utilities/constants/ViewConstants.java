package com.hms.poc.utilities.constants;

public enum ViewConstants {
    INDEX("templates/index"),

    MANAGE_PATIENT("templates/patient/managePatients"),
    PATIENT_LIST_VIEW("templates/patient/patientsList"),
    PATIENT_DETAIL_VIEW("templates/patient/patient"),

    MANAGE_INSCMP("templates/insuranceCompany/manageInsCmp"),
    ADD_INSCMP("templates/insuranceCompany/quickAddCompany"),

    MANAGE_PATIENT_INS("templates/patientInsurance/managePatientIns"),
    PATIENT_INSURANCE_VIEW("templates/patientInsurance/patientInsurance"),
    INSCMP_SELECT_VIEW("templates/patientInsurance/InsuranceCompanySelect"),
    MANAGE_DOCUMENT("templates/document/manageDocuments"),
    MANAGE_PATIENT_EHR("templates/document/manageHealthRecords"),
    HMS_ERR_PAGE("error/HMSAppError"),
    ERROR("error/error"),
    ERROR_500("error/500"),
    ERROR_404("error/404");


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
