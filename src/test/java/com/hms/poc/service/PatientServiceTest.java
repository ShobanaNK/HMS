package com.hms.poc.service;

import com.hms.poc.model.PatientProjection;
import com.hms.poc.repository.PatientDBRepository;
import com.hms.poc.service.common.HMSSecurityService;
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

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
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

    private List<PatientProjection> patients = new ArrayList<>();

    @BeforeEach
    void setUp() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        patients = List.of(
                new PatientProjection(1L, "Patient 1", Date.valueOf(LocalDate.parse("1990/10/10", formatter)), "Male", "abc1-xyc2-2323-2323", "Chennai", null),
                new PatientProjection(2L, "Patient 2", Date.valueOf(LocalDate.parse("1990/08/23", formatter)), "Female", "cds2-ffdf-2323-1111", "Chennai", null),
                new PatientProjection(3L, "Patient 3", Date.valueOf(LocalDate.parse("1990/08/23", formatter)), "Female", "cds2-ffdf-2323-1111", "Chennai", null),
                new PatientProjection(4L, "Patient 4", Date.valueOf(LocalDate.parse("1980/08/23", formatter)), "Male", "cds2-cccx-3465-1111", "Chennai", null)
        );
    }

    @DisplayName("Patient Service - get all patients")
    @Test
    void shouldReturnAllPatients() {

        // Mock patient repository
        when(patientRepository.findPatients(0, 10, true, "", "", "")).thenReturn(patients);

        // Test will all patients returned by the service.
        assertEquals(patients.size(), patientService.getPatients(1, 10, true, "", "", "").size());
    }
}