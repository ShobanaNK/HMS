package com.hms.poc.service;

import com.hms.poc.model.entity.Patient;
import com.hms.poc.repository.PatientDBRepository;
import com.hms.poc.service.mapper.PatientEntityMapper;
import com.hms.poc.service.mapper.PatientEntityMapperImpl;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @InjectMocks
    PatientService patientService;

    @Mock
    PatientDBRepository patientRepository;

    @Mock
    HMSSecurityService hmsSecurityService;

    // Invokes existing implementation for unmocked sub.
    @Spy
    PatientEntityMapper patientEntityMapper = new PatientEntityMapperImpl();

    private List<Patient> patients = new ArrayList<>();

    @BeforeEach
    void setUp() {
        patients = List.of(
                new Patient(1L, "Patient 1", "10/10/1990", "Male", "abc1-xyc2-2323-2323", null, null),
                new Patient(2L, "Patient 2", "23/08/1990", "Female", "cds2-ffdf-2323-1111", null, null),
                new Patient(3L, "Patient 3", "23/08/1990", "Female", "cds2-ffdf-2323-1111", null, null),
                new Patient(4L, "Patient 4", "23/08/1980", "Male", "cds2-cccx-3465-1111", null, null )
        );
    }

    //@DisplayName("Patient Service - get all patients")
    //@Test
    void shouldReturnAllPatients() {

        // Mock patient repository
        when(patientRepository.findAllPatients(false)).thenReturn(patients);

        // Test will all patients returned by the service.
        assertEquals(patients.size(), patientService.getPatients().size());
    }
}