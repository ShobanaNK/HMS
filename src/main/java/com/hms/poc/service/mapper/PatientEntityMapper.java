package com.hms.poc.service.mapper;

import com.hms.poc.model.entity.Patient;
import com.hms.poc.model.dto.PatientDto;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring")
//nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
// Commenting above as null fields can be mapped to null, however will not be updated in db as per the repository
public interface PatientEntityMapper {
    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = ".", source = ".")
    })
    void mapPatientDtoToPatient(PatientDto dto, @MappingTarget Patient patient);

    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = "isDeleted", source = "deletedon", qualifiedByName = "getDeletedFlag"),
            @Mapping(target = ".", source = ".")
    })
    void mapPatientToPatientDto(Patient entity, @MappingTarget PatientDto patientDto);

    @IterableMapping(qualifiedByName = "toPatientDTO")
    void mapPatientListToPatientDtoList(List<Patient> patientList, @MappingTarget List<PatientDto> patientDtoList);

    @Named("toPatientDTO")
    @Mappings({
            @Mapping(target = "id", source = "id"),
            @Mapping(target = "isDeleted", source = "deletedon", qualifiedByName = "getDeletedFlag"),
            @Mapping(target = ".", source = ".")
    })
    PatientDto toPatientDTO(Patient patient);


    @Named("getDeletedFlag")
    default Boolean getDeletedFlag(String deletedon) {
        return deletedon == null ? false : true;
    }
}
