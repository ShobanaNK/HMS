package com.hms.poc.service.mapper;

import com.hms.poc.model.Patient;
import com.hms.poc.model.dto.PatientDto;
import jdk.jfr.Description;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class EntityMapperTest {

    /*
    Since we are manually creating the required object, Mockito automatic
    mock injection may not work. In case mock injection is required (not in this case though),
    use  ReflectionTestUtils.setField(patientService, "patientRepository", patientRepository); to manually inject mocks.
    or pass in the mock in the contructor while object creation (in setUp) if constructor is available.
     */
    // EntityMapperImpl is the Auto generated class through annotations available under build->generated->sources->annotationProecssor
    @InjectMocks //@Spy can only be used instead of Mock.
    EntityMapper entityMapper = new EntityMapperImpl();


    @BeforeEach
    void setUp() {
        System.out.println("Setup of Entity Mapper tests");

    }

    @DisplayName("Test Partial mapping of Patient dto to patient entity")
    @Test
    void testPatientMapper() {
        Patient patient = new Patient(1, "Patient 1", "10/10/1990", "Male", "abc1-xyc2-2323-2323", null);
        PatientDto patientDto = new PatientDto(1, "Patient 2", null, null, null, null);

        entityMapper.mapPatientDtoToPatient(patientDto, patient);
        System.out.println(patientDto);
        System.out.println(patient.toString());
        assertSame(patientDto.getName(), patient.getName());
    }

}