package com.hms.poc.repository.openehr.implementation;

import com.hms.poc.model.dto.TemplateDto;
import com.hms.poc.model.entity.TemplateStore;
import com.hms.poc.repository.openehr.CustomTemplateRepo;
import org.jooq.DSLContext;
import org.jooq.impl.DSL;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import static com.hms.poc.repository.openehr.implementation.EHRTableSchemas.deletedOnF;
import static com.hms.poc.repository.openehr.implementation.EHRTableSchemas.templateIdF;

@Repository
public class CustomTemplateRepoImpl implements CustomTemplateRepo {
    private final DSLContext dsl;

    @Autowired
    public CustomTemplateRepoImpl(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Override
    public Optional<TemplateStore> findByTemplateId(String templateId) {
        TemplateStore templateStore = dsl.selectFrom(DSL.table("ehr.template_store"))
                .where(templateIdF.eq(templateId))
                .and(deletedOnF.isNull())
                .fetchOneInto(TemplateStore.class);

        return Optional.ofNullable(templateStore);
    }

    @Override
    public Boolean saveTemplateElements(TemplateDto templateDto) {
        // get id for the template

        // For each element,
        //      get archetype id, create if not exists,
        //      insert into template elements.
        return null;
    }
}
