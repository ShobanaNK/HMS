package com.hms.poc.service.mapper;

import com.hms.poc.model.PatientInsurance;
import com.hms.poc.model.dto.PatientDto;
import com.hms.poc.model.entity.Patient;
import org.mapstruct.*;

import java.sql.Date;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Optional;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface PatientInsuranceEntityMerger {

    @Mapping(target = "id", source = "dbInsurance.id")
    @Mapping(target = "patientId", source = "dbInsurance.patientId")
    @Mapping(target = "insuranceType", expression = "java(mergeIfEmpty(dto.insuranceType(), dbInsurance.insuranceType()))")
    @Mapping(target = "insuranceCompanyId", expression = "java(mergeIfEmpty(dto.insuranceCompanyId(), dbInsurance.insuranceCompanyId()))")
    @Mapping(target = "policyNumber", expression = "java(mergeIfEmpty(dto.policyNumber(), dbInsurance.policyNumber()))")
    @Mapping(target = "groupNumber", expression = "java(mergeIfEmpty(dto.groupNumber(), dbInsurance.groupNumber()))")
    @Mapping(target = "subscriberId", expression = "java(mergeIfEmpty(dto.subscriberId(), dbInsurance.subscriberId()))")
    @Mapping(target = "effectiveDate", expression = "java(mergeIfEmpty(dto.effectiveDate(), dbInsurance.effectiveDate()))")
    @Mapping(target = "expirationDate", expression = "java(mergeIfEmpty(dto.expirationDate(), dbInsurance.expirationDate()))")
    @Mapping(target = "lastUpdatedOn", expression = "java(getCurrentTimestamp())")
    @Mapping(target = "lastUpdatedBy", expression = "java(getCurrentUser())")
    @Mapping(target = "deletedOn", source = "dbInsurance.deletedOn")
    @Mapping(target = "deletedBy", source = "dbInsurance.deletedBy")
    PatientInsurance mergeDTOtoDbInsurance(PatientInsurance dto, PatientInsurance dbInsurance);



    @Named("getCurrentUser")
    default String getCurrentUser() {
        return "TEST_CREATOR";
    }

    default OffsetDateTime getCurrentTimestamp() {
        return OffsetDateTime.now();
    }

    // Helper method to merge if the dto value is null
    default <T> T mergeIfEmpty(T dtoValue, T patientValue) {
        return (dtoValue == null) ? patientValue : dtoValue;
    }
}
