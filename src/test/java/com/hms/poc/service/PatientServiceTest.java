package com.hms.poc.service;

import com.hms.poc.model.Patient;
import com.hms.poc.repository.PatientDBRepository;
import com.hms.poc.service.mapper.EntityMapper;
import com.hms.poc.service.mapper.EntityMapperImpl;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.doNothing;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @InjectMocks
    PatientService patientService;

    @Mock
    PatientDBRepository patientRepository;

    @Mock
    HMSSecurityService hmsSecurityService;

    @Spy
    EntityMapper entityMapper = new EntityMapperImpl();

    private List<Patient> patients = new ArrayList<>();

    @BeforeEach
    void setUp() {
        patients = List.of(
                new Patient(1, "Patient 1", "10/10/1990", "Male", "abc1-xyc2-2323-2323", null),
                new Patient(2, "Patient 2", "23/08/1990", "Female", "cds2-ffdf-2323-1111", null),
                new Patient(3, "Patient 3", "23/08/1990", "Female", "cds2-ffdf-2323-1111", null),
                new Patient(4, "Patient 4", "23/08/1980", "Male", "cds2-cccx-3465-1111", null )
        );
    }

    @DisplayName("Patient Service - get all patients")
    @Test
    void shouldReturnAllPatients() {

        // Mock patient repository
        when(patientRepository.findAll()).thenReturn(patients);
//        doNothing().when(hmsSecurityService).enableFilters();

        // Test will all patients returned by the service.
        assertEquals(patients.size(), patientService.getPatients().size());
    }
}