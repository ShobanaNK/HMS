package com.hms.poc.model;

public record PatientListFilter(
    Boolean includeDeletedFilter,
    String namePatternFilter,
    String genderFilter,
    String aadharIdPatternFilter,
    Integer page,
    Integer size,
    Integer totalPages){
}
