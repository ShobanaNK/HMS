package com.hms.poc.service.mapper;

import com.hms.poc.model.entity.Patient;
import com.hms.poc.model.dto.PatientDto;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class PatientEntityMapperTest {

    /*
    Since we are manually creating the required object, Mockito automatic
    mock injection may not work. In case mock injection is required (not in this case though),
    use  ReflectionTestUtils.setField(patientService, "patientRepository", patientRepository); to manually inject mocks.
    or pass in the mock in the contructor while object creation (in setUp) if constructor is available.
     */
    // EntityMapperImpl is the Auto generated class through annotations available under build->generated->sources->annotationProecssor
    @InjectMocks //@Spy can only be used instead of Mock.
            PatientEntityMapper patientEntityMapper = new PatientEntityMapperImpl();


    @BeforeEach
    void setUp() {
        System.out.println("Setup of Entity Mapper tests");

    }

    @DisplayName("Test Partial mapping of Patient dto to patient entity")
    @Test
    void testPatientMapper() {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        Patient patient = new Patient(1L, "Patient 1", Date.valueOf(LocalDate.parse("1990/10/10", formatter)), "Male", null, "Chennai", "abc1-xyc2-2323-2323", null, "1234567899", null, "Emergency Contact", "Mother", "9987654321",null,"TEST_CREATOR_SAMPLE",null, "TEST_CREATOR_SAMPLE",null,null, null);
        PatientDto patientDto = new PatientDto(Optional.of(1L), "Patient 2", null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null, null);

        Patient updatedPatient = patientEntityMapper.mergeDTOtoPatient(patientDto, patient);
        System.out.println(patientDto);
        System.out.println(updatedPatient.toString());
        assertSame(patientDto.name(), updatedPatient.name());
        assertSame(patient.dob(), updatedPatient.dob());
    }
}