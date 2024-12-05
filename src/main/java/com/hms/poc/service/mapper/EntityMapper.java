package com.hms.poc.service.mapper;

import com.hms.poc.model.Patient;
import com.hms.poc.model.dto.PatientDto;
import org.mapstruct.*;

import java.lang.annotation.Target;
import java.util.List;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface EntityMapper {
    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = ".", source = ".")
    })
    void mapPatientDtoToPatient(PatientDto dto, @MappingTarget Patient patient);

    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = ".", source = ".")
    })
    void mapPatientListToPatientDtoList(List<Patient> patientList, @MappingTarget List<PatientDto> patientDtoList);

    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = ".", source = ".")
    })
    void mapPatientToPatientDto(Patient entity, @MappingTarget PatientDto patientDto);
}
