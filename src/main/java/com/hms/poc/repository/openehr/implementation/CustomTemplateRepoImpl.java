package com.hms.poc.repository.openehr.implementation;

import com.hms.poc.model.entity.TemplateStore;
import com.hms.poc.repository.openehr.CustomTemplateRepo;
import com.hms.poc.repository.openehr.TemplateRepository;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.impl.DSL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.util.Optional;

@Repository
public class CustomTemplateRepoImpl implements CustomTemplateRepo {
    private final DSLContext dsl;

    @Autowired
    public CustomTemplateRepoImpl(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public Optional<TemplateStore> findByTemplateId(String templateId) {
        Field<String> templateIdField = DSL.field("template_id", String.class);
        Field<OffsetDateTime> deletedOnField = DSL.field("deleted_on", OffsetDateTime.class);

        TemplateStore templateStore = dsl.selectFrom(DSL.table("template_store"))
                .where(templateIdField.eq(templateId))
                .and(deletedOnField.isNull())
                .fetchOneInto(TemplateStore.class);

        return Optional.ofNullable(templateStore);
    }
}
