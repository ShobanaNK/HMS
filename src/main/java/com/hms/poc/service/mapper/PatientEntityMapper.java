package com.hms.poc.service.mapper;

import com.hms.poc.model.entity.Patient;
import com.hms.poc.model.dto.PatientDto;
import org.mapstruct.*;

import java.sql.Date;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PatientEntityMapper {
    // not mapping the isDeleted field as it shouldn't be changed by the user manually,
    // has to use delete api
    @Mappings({
            @Mapping(target = "id", expression = "java(dto.id().orElse(null))"),
            @Mapping(target = "dob", source = "dob", qualifiedByName = "getPatientDOB"),
            @Mapping(target = ".", source = ".")
    })
    Patient mapPatientDtoToPatient(PatientDto dto);

    @Mapping(target = "id", source = "patient.id")
    @Mapping(target = "name", expression = "java(mergeIfEmpty(dto.name(), patient.name()))")
    @Mapping(target = "dob", expression = "java(mergeDOB(dto.dob(), patient.dob()))")
    @Mapping(target = "gender", expression = "java(mergeIfEmpty(dto.gender(), patient.gender()))")
    @Mapping(target = "aadharId", expression = "java(mergeIfEmpty(dto.aadharId(), patient.aadharId()))")
    Patient mergeDTOtoPatient(PatientDto dto, Patient patient);

    @Mappings({
            @Mapping(target = "id", expression = "java(Optional.ofNullable(entity.id()))"),
            @Mapping(target = "dob", source = "dob", qualifiedByName = "loadPatientDtoDOB"),
            @Mapping(target = "deletedDate", source = "deletedOn", qualifiedByName = "setDeletedDto"),
            @Mapping(target = "deletedByName", source = "deletedBy"),
            @Mapping(target = ".", source = ".")
    })
    PatientDto mapPatientToPatientDto(Patient entity);


    @IterableMapping(qualifiedByName = "toPatientDTO")
    List<PatientDto> mapPatientListToPatientDtoList(List<Patient> patientList);

    @Named("toPatientDTO")
    @Mappings({
            @Mapping(target = "id", expression = "java(Optional.ofNullable(patient.id()))"),
            //@Mapping(target = "id", source = "id"),
            @Mapping(target = "dob", source = "dob", qualifiedByName = "loadPatientDtoDOB"),
            @Mapping(target = "deletedDate", source = "deletedOn", qualifiedByName = "setDeletedDto"),
            @Mapping(target = "deletedByName", source = "deletedBy"),
            @Mapping(target = ".", source = ".")
    })
    PatientDto toPatientDTO(Patient patient);


    @Named("setDeletedDto")
    default Optional<String> getDeletedFlag(OffsetDateTime deletedOn) {
        String deletedOnString = null;
        if (deletedOn != null) {
            deletedOnString = deletedOn.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        }
        return Optional.ofNullable(deletedOnString);
    }

    @Named("getPatientDOB")
    default Date getPatientDOB(String dob) {
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        return Date.valueOf(LocalDate.parse(dob, formatter));
    }

    @Named("loadPatientDtoDOB")
    default String loadPatientDtoDOB(Date sqlDob) {
        LocalDate localDob = sqlDob.toLocalDate();

        // Use DateTimeFormatter to format LocalDate as yyyy/MM/dd
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        return localDob.format(formatter);
    }

    // Helper method to merge if the dto value is null
    default <T> T mergeIfEmpty(T dtoValue, T patientValue) {
        return (dtoValue == null) ? patientValue : dtoValue;
    }

    default Date mergeDOB(String dtoValue, Date patientValue) {
        if (dtoValue != null) {
            return getPatientDOB(dtoValue);
        } else {
            return patientValue;
        }
    }
}
