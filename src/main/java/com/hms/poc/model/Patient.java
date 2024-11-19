package com.hms.poc.model;

public record Patient(
    Integer id,
    String name,
    String dob,
    String gender,
    String aadharid) {

}
