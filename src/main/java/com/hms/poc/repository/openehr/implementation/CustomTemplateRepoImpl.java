package com.hms.poc.repository.openehr.implementation;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hms.poc.model.TemplateElement;
import com.hms.poc.model.TemplateInput;
import com.hms.poc.model.dto.TemplateDto;
import com.hms.poc.model.entity.TemplateStore;
import com.hms.poc.repository.openehr.CustomTemplateRepo;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import org.jooq.DSLContext;
import org.jooq.JSONB;
import org.jooq.Record1;
import org.jooq.impl.DSL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import java.util.Optional;

import static com.hms.poc.repository.openehr.implementation.EHRTableSchemas.*;

@Repository
public class CustomTemplateRepoImpl implements CustomTemplateRepo {
    private final DSLContext dsl;
    private Logger logger = LoggerFactory.getLogger(CustomTemplateRepoImpl.class);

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
        String templateId = templateDto.templateId();
        Long tempId = dsl.select(idF)
                .from(templateStoretable)
                .where(templateIdF.eq(templateId))
                .and(deletedOnF.isNull())
                .fetchOneInto(Long.class);

        if (tempId == null) {
            logger.error("Unknown template {}", templateId);
            return false;
        }
        // For each element,
        //      get archetype id, create if not exists,
        //      insert into template elements.
        try {
            dsl.transaction(cfg -> { // transaction - ALl or none
                DSLContext transDsl = DSL.using(cfg);
                for (TemplateElement element : templateDto.templateElements()) {
                    Long archetypeLongId = transDsl.select(idF)
                            .from(archetypesTable)
                            .where(archetypeIdF.eq(element.archetypeId()))
                            .and(activeF.eq(true))
                            .fetchOneInto(Long.class);

                    if (archetypeLongId == null) {

                        Record1<Long> newarcheId = transDsl.insertInto(archetypesTable)
                                .set(archetypeIdF, element.archetypeId())
                                .set(nameF, element.name())
                                .set(activeF, true)
                                //.set(inputsF, element.inputs())
                                .returningResult(idF)
                                .fetchOne();

                        archetypeLongId = newarcheId.value1();

                        if (newarcheId == null) {
                            logger.error("Error creating new archetype {}", element.name());
                            throw new InternalServerException("Error creating new archetype.");
                        }

                        // parse inputs
                        for (TemplateInput templateInput : element.inputs()) {
                            ObjectMapper mapper = new ObjectMapper();
                            transDsl.insertInto(archetypeinputsTable)
                                    .set(archetypeIdentifierF, archetypeLongId)
                                    .set(suffixF, templateInput.suffix())
                                    .set(typeF, templateInput.type())
                                    .set(defaultValueF, templateInput.defaultValue())
                                    .set(validationF, JSONB.valueOf(templateInput.validation()))
                                    .set(listF, JSONB.valueOf(templateInput.list()))
                                    .execute();
                        }
                    }
                    // insert the template elements
                    Record1<Long> elementId = transDsl.insertInto(templateElementsTable)
                            .set(templateIdentifierF, tempId)
                            .set(pathF, element.path())
                            .set(archetypeIdentifierF, archetypeLongId)
                            .returningResult(idF)
                            .fetchOne();

                    if (elementId == null) {
                        logger.error("Error inserting template element");
                        throw new InternalServerException("Error inserting template element");
                    }
                }
            });
        } catch (Exception ex) {
            logger.error("Exception while processing template elements.");
            // trigger issue notification/alert.
            logger.error(ex.toString());
            ex.printStackTrace();
            return false;
        }
        return true;
    }
}
