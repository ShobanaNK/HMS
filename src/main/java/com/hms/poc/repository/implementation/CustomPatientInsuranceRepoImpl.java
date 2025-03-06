package com.hms.poc.repository.implementation;

import com.hms.poc.model.PatientInsurance;
import com.hms.poc.repository.CustomPatientInsuranceRepo;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.beans.factory.annotation.Autowired;

import java.util.List;

import static org.jooq.impl.DSL.currentTimestamp;

public class CustomPatientInsuranceRepoImpl implements CustomPatientInsuranceRepo {

    private final DSLContext dsl;

    @Autowired
    public CustomPatientInsuranceRepoImpl(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public List<PatientInsurance> findAllInsurancesForPatient(Long patientId, Boolean includeDeleted) {
        return dsl.selectFrom(DSL.table("patients.patient_insurance"))
                .where(includeDeleted? DSL.noCondition(): DSL.field("deleted_on").isNull())
                .and(DSL.field("patient_id").equal(patientId))
                .fetchInto(PatientInsurance.class);
    }

    @Override
    public int softDelete(Long id) {
        //return 0;
        return dsl.update(DSL.table("patients.patient_insurance"))
                .set(DSL.field("deleted_by"), "TEST_DELETER")
                .set(DSL.field("deleted_on"), currentTimestamp())
                .where(DSL.field("id").eq(id))
                .execute();
    }
}
