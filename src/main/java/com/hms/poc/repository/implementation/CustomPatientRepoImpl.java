package com.hms.poc.repository.implementation;

import com.hms.poc.model.entity.Patient;
import com.hms.poc.repository.CustomPatientRepo;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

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
    public int softDelete(Long id) {
        //return 0;
        return dsl.update(DSL.table("patients.patient"))
                .set(DSL.field("deleted_by"), "TEST")
                .set(DSL.field("deleted_on"), currentTimestamp())
                .where(DSL.field("id").eq(id))
                .execute();
    }
}
