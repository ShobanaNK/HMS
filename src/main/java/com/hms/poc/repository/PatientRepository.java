package com.hms.poc.repository;

import java.util.ArrayList;
import java.util.List;

import org.springframework.stereotype.Repository;

import com.hms.poc.model.Patient;

@Repository
/**
 * PatientRepository
 * Deprecated in favour of PatientDBRepository
 */
public class PatientRepository {

    private List<Patient> patients = new ArrayList<>();

    public PatientRepository() {
        patients = List.of(
            new Patient(1, "Patient 1", "10/10/1990", "Male", "abc1-xyc2-2323-2323", null),
            new Patient(2, "Patient 2", "23/08/1990", "Female", "cds2-ffdf-2323-1111", null),
            new Patient(3, "Patient 3", "23/08/1990", "Female", "cds2-ffdf-2323-1111", null)
        );
    }

    public List<Patient> getAllPatients() {
        return patients;
    }
/*
    public Patient findByPatientId(Integer id){
        return patients.stream().filter(a -> a.id().equals(id)).findFirst().orElse(null);
    }

    public List<Patient> findByAadharid(String aadharid){
        return patients.stream().filter(a -> a.aadharId().equals(aadharid)).toList();
    }

 */
}
