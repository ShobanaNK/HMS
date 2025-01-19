package com.hms.poc.controller;

import com.hms.poc.model.dto.PatientDto;
import com.hms.poc.service.HMSSecurityService;
import com.hms.poc.service.PatientService;
import com.hms.poc.utilities.Exceptions.AccessException;
import com.hms.poc.utilities.ViewConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.ModelAndView;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.when;

// With @SpringBootTest annotation the whole Spring Boot application gets starts up
// to get all the injection and spring boot wiring in place which is not required
// for running unit tests and it could also potentially slow down the testing process
// hence replacing SpringBootTest annotations with below @ExtendWith(MockitoExtension.class) for JUnit 5.
@ExtendWith(MockitoExtension.class)
class PatientControllerTest {

    @InjectMocks
    PatientController patientController;

    @Mock
    PatientService patientService;

    @Mock
    HMSSecurityService hmsSecurityService;

    private List<PatientDto> patients = new ArrayList<>();
    private final String user = "Test";

    @BeforeEach
    void setUp() {
        // Set up the test data.
        patients = List.of(
                new PatientDto(Optional.of(1L), "Patient 1", "10/10/1990", "Male", "abc1-xyc2-2323-2323", null, null),
                new PatientDto(Optional.of(2L), "Patient 2", "23/08/1990", "Female", "cds2-ffdf-2323-1111", null, null)
        );
    }

    @DisplayName("Patient Controller - all patients - with Access")
    @Test
    void getAllPatients_shouldAccessAllPatientsWithAccess() {
        when(patientService.getPatients(true)).thenReturn(patients);
        when(hmsSecurityService.isAuthorised(user, "VIEW_ALL_PATIENTS")).thenReturn(true);
        // converting the Iterable to List
        assertEquals(ViewConstants.PATIENT_LIST_VIEW.getDescription(), ((ModelAndView)patientController.getAllPatients(true)).getViewName());
    }

    @DisplayName("Patient Controller - all patients - with not access")
    @Test
    void getAllPatients_shouldThrowExceptionWithNoAccess() {
        when(hmsSecurityService.isAuthorised(user, "VIEW_ALL_PATIENTS")).thenReturn(false);
        assertThrows(AccessException.class, () -> patientController.getAllPatients(true));
    }
}