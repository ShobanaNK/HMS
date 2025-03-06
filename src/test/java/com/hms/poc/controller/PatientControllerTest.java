package com.hms.poc.controller;

import com.hms.poc.model.PatientProjection;
import com.hms.poc.service.common.HMSSecurityService;
import com.hms.poc.service.PatientService;
import com.hms.poc.utilities.Exceptions.AccessException;
import com.hms.poc.utilities.constants.ViewConstants;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.servlet.ModelAndView;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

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

    private List<PatientProjection> patients = new ArrayList<>();
    private final String user = "Test";

    @BeforeEach
    void setUp() {
        // Set up the test data.
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");

        // Convert the LocalDate to java.sql.Date

       /* PatientProjection patient = mock(PatientProjection.class);

        when(patient.getId()).thenReturn(1L);
        when(patient.getName()).thenReturn("Patient 1");
        LocalDate localDate = LocalDate.parse("1990/10/10", formatter);
        Date sqlDate = Date.valueOf(localDate);
        when(patient.getDob()).thenReturn(sqlDate);
        when(patient.getGender()).thenReturn("Male");
        when(patient.getAadharId()).thenReturn("abc1-xyc2-2323-2323");
        when(patient.getDeletedOn()).thenReturn(null);

        patients.add(patient);*/

        LocalDate localDate = LocalDate.parse("1990/10/10", formatter);
        LocalDate localDate2 = LocalDate.parse("1990/08/23", formatter);
        patients = List.of(
                new PatientProjection(1L, "Patient 1", Date.valueOf(localDate), "Male", "abc1-xyc2-2323-2323", "Chennai", null),
                new PatientProjection(2L, "Patient 2", Date.valueOf(localDate2), "Female", "cds2-ffdf-2323-1111", "Chennai", null)
        );
    }

    @DisplayName("Patient Controller - all patients - with Access")
    @Test
    void getAllPatients_shouldAccessAllPatientsWithAccess() {
        when(patientService.getPatients(1, 10, true, "", "", "")).thenReturn(patients);
        when(hmsSecurityService.isAuthorised(user, "VIEW_ALL_PATIENTS")).thenReturn(true);
        // converting the Iterable to List
        assertEquals(ViewConstants.PATIENT_LIST_VIEW.getDescription(), ((ModelAndView)patientController.getAllPatients(1, 10, 1, "list", true, "", "", "")).getViewName());
    }

    @DisplayName("Patient Controller - all patients - with not access")
    @Test
    void getAllPatients_shouldThrowExceptionWithNoAccess() {
        when(hmsSecurityService.isAuthorised(user, "VIEW_ALL_PATIENTS")).thenReturn(false);
        assertThrows(AccessException.class, () -> patientController.getAllPatients(1, 10, 1, "list", true, "", "", ""));
    }
}