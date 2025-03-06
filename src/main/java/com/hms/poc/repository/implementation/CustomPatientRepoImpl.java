package com.hms.poc.repository.implementation;

import com.hms.poc.model.PatientProjection;
import com.hms.poc.model.entity.Patient;
import com.hms.poc.repository.CustomPatientRepo;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.impl.DSL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.sql.Date;
import java.time.OffsetDateTime;
import java.util.List;

import static org.jooq.impl.DSL.currentTimestamp;

@Repository
public class CustomPatientRepoImpl implements CustomPatientRepo {

    private final DSLContext dsl;

    @Autowired
    public CustomPatientRepoImpl(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public List<Patient> findAllActivePatients() {
        return dsl.selectFrom(DSL.table("patients.patient"))
                .where(DSL.field("deleted_on").isNull())
                .fetchInto(Patient.class);
    }

    @Override
    public List<PatientProjection> findPatients(int offset, int limit, Boolean includeDeleted, String namePattern, String genderCond, String aadharIdPattern) {
        Field<String> name = DSL.field("name", String.class);
        Field<Long> id = DSL.field("id", Long.class);
        Field<Date> dob = DSL.field("dob", Date.class);
        Field<String> gender = DSL.field("gender", String.class);
        Field<String> aadharId = DSL.field("aadhar_id", String.class);
        Field<OffsetDateTime> deletedOn = DSL.field("deleted_on", OffsetDateTime.class);
        Field<String> location = DSL.field("location", String.class);

        return dsl.select(id, name,dob, gender,aadharId, location, deletedOn)
                .from(DSL.table("patients.patient"))
                .where(includeDeleted? DSL.noCondition(): deletedOn.isNull())
                .and(namePattern.isEmpty() ? DSL.noCondition(): name.likeIgnoreCase("%"+namePattern+"%"))
                .and(genderCond.isEmpty() ? DSL.noCondition(): gender.eq(genderCond))
                .and(aadharIdPattern.isEmpty() ? DSL.noCondition(): aadharId.likeIgnoreCase("%"+aadharIdPattern+"%"))
                .limit(limit)
                .offset(offset)
                .fetchInto(PatientProjection.class);
    }

    @Override
    public Integer getPatientsCount(Boolean includeDeleted, String namePattern, String genderCond, String aadharIdPattern) {
        Field<String> name = DSL.field("name", String.class);
        Field<String> gender = DSL.field("gender", String.class);
        Field<String> aadharId = DSL.field("aadhar_id", String.class);
        Field<OffsetDateTime> deletedOn = DSL.field("deleted_on", OffsetDateTime.class);

        return dsl.selectCount()
                .from(DSL.table("patients.patient"))
                .where(includeDeleted? DSL.noCondition(): deletedOn.isNull())
                .and(namePattern.isEmpty() ? DSL.noCondition(): name.likeIgnoreCase("%"+namePattern+"%"))
                .and(genderCond.isEmpty() ? DSL.noCondition(): gender.eq(genderCond))
                .and(aadharIdPattern.isEmpty() ? DSL.noCondition(): aadharId.likeIgnoreCase("%"+aadharIdPattern+"%"))
                .fetchOneInto(Integer.class);
    }

    @Override
    public int softDelete(Long id) {
        //return 0;
        return dsl.update(DSL.table("patients.patient"))
                .set(DSL.field("deleted_by"), "TEST")
                .set(DSL.field("deleted_on"), currentTimestamp())
                .where(DSL.field("id").eq(id))
                .execute();
    }

    @Override
    public boolean isActive(Long id) {
        Integer count = dsl.selectCount()
                .from(DSL.table("patients.patient"))
                .where(DSL.field("id").eq(id))
                .and(DSL.field("deleted_on").isNull()) // Active if deleted_on is NULL
                .fetchOneInto(Integer.class);

        return count != null && count > 0;
    }
}
