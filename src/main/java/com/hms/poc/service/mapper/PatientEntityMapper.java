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
    // not mapping the deleted/created field as it shouldn't be changed by the user manually,
    @Mappings({
            @Mapping(target = "id", expression = "java(dto.id().orElse(null))"),
            @Mapping(target = "dob", source = "dob", qualifiedByName = "getPatientDOB"),
            @Mapping(target = "createdBy", expression = "java(getCurrentUser())"),
            @Mapping(target = "lastUpdatedBy", expression = "java(getCurrentUser())"),
            @Mapping(target = ".", source = ".")
    })
    Patient mapPatientDtoToPatient(PatientDto dto);

    @Mapping(target = "id", source = "patient.id")
    @Mapping(target = "name", expression = "java(mergeIfEmpty(dto.name(), patient.name()))")
    @Mapping(target = "dob", expression = "java(mergeDOB(dto.dob(), patient.dob()))")
    @Mapping(target = "gender", expression = "java(mergeIfEmpty(dto.gender(), patient.gender()))")
    @Mapping(target = "address", expression = "java(mergeIfEmpty(dto.address(), patient.address()))")
    @Mapping(target = "location", expression = "java(mergeIfEmpty(dto.location(), patient.location()))")
    @Mapping(target = "aadharId", expression = "java(mergeIfEmpty(dto.aadharId(), patient.aadharId()))")
    @Mapping(target = "abhaId", expression = "java(mergeIfEmpty(dto.abhaId(), patient.abhaId()))")
    @Mapping(target = "phoneNumber", expression = "java(mergeIfEmpty(dto.phoneNumber(), patient.phoneNumber()))")
    @Mapping(target = "emailId", expression = "java(mergeIfEmpty(dto.emailId(), patient.emailId()))")
    @Mapping(target = "emergencyContactName", expression = "java(mergeIfEmpty(dto.emergencyContactName(), patient.emergencyContactName()))")
    @Mapping(target = "emergencyRelation", expression = "java(mergeIfEmpty(dto.emergencyRelation(), patient.emergencyRelation()))")
    @Mapping(target = "emergencyContactNumber", expression = "java(mergeIfEmpty(dto.emergencyContactNumber(), patient.emergencyContactNumber()))")
    @Mapping(target = "emergencyEmailId", expression = "java(mergeIfEmpty(dto.emergencyEmailId(), patient.emergencyEmailId()))")
    @Mapping(target = "lastUpdatedBy", expression = "java(getCurrentUser())")
    @Mapping(target = "lastUpdatedOn", expression = "java(OffsetDateTime.now())")
    Patient mergeDTOtoPatient(PatientDto dto, Patient patient);

    @Mappings({
            @Mapping(target = "id", expression = "java(Optional.ofNullable(entity.id()))"),
            @Mapping(target = "dob", source = "dob", qualifiedByName = "loadPatientDtoDOB"),
            @Mapping(target = "deletedDate", source = "deletedOn", qualifiedByName = "setDeletedDto"),
            @Mapping(target = "createdDate", source = "createdOn", qualifiedByName = "getFormattedDateString"),
            @Mapping(target = "lastUpdatedByDate", source = "lastUpdatedOn", qualifiedByName = "getFormattedDateString"),
            @Mapping(target = "deletedByName", source = "deletedBy"),
            @Mapping(target = "createdByName", source = "createdBy"),
            @Mapping(target = "lastUpdatedByName", source = "lastUpdatedBy"),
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
            @Mapping(target = "createdDate", source = "createdOn", qualifiedByName = "getFormattedDateString"),
            @Mapping(target = "lastUpdatedByDate", source = "lastUpdatedOn", qualifiedByName = "getFormattedDateString"),
            @Mapping(target = "deletedByName", source = "deletedBy"),
            @Mapping(target = "lastUpdatedByName", source = "lastUpdatedBy"),
            @Mapping(target = "createdByName", source = "createdBy"),
            @Mapping(target = ".", source = ".")
    })
    PatientDto toPatientDTO(Patient patient);


    @Named("setDeletedDto")
    default Optional<String> setDeletedDto(OffsetDateTime deletedOn) {
        String deletedOnString = null;
        if (deletedOn != null) {
            deletedOnString = deletedOn.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        }
        return Optional.ofNullable(deletedOnString);
    }

    @Named("getFormattedDateString")
    default String getFormattedDateString(OffsetDateTime createdOn) {
        String createdOnString = null;
        if (createdOn != null) {
            createdOnString = createdOn.format(DateTimeFormatter.ISO_ZONED_DATE_TIME);
        }
        return createdOnString;
    }

    @Named("getCurrentUser")
    default String getCurrentUser() {
        return "TEST_CREATOR";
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
