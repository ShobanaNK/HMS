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
import org.springframework.cache.annotation.CachePut;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Repository;

import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import static com.hms.poc.repository.openehr.implementation.EHRTableSchemas.*;
import static com.hms.poc.utilities.constants.CacheConstants.ARCHETTYPES;
import static com.hms.poc.utilities.constants.CacheConstants.ARCHETTYPES_MAPPINGS;

@Repository
public class CustomTemplateRepoImpl implements CustomTemplateRepo {
    private final DSLContext dsl;
    private Logger logger = LoggerFactory.getLogger(CustomTemplateRepoImpl.class);

    @Autowired
    public CustomTemplateRepoImpl(DSLContext dsl) {
        this.dsl = dsl;
    }

    @Autowired
    private Environment environment;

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


    @CachePut(ARCHETTYPES)
    public Map<Long, String> fetchArchetypes() {
        HashMap<Long, String> resultMap = new HashMap<>();
        logger.debug("Loading the archetypes....");
        // Assuming your generated JOOQ table class is called Ehr.ARACHETYPES
        // and it's in the `ehr` schema
        var records = dsl.select(archetypeIdF, idF)
                .from(archetypesTable)
                .where(activeF.eq(true))
                .fetch();

        records.forEach(record -> resultMap.put(
                record.get(idF),
                record.get(archetypeIdF)
        ));

        logger.debug("---- Archetypes in system -----");
        logger.debug(resultMap.toString());
        // loading test data in dev
        if (resultMap.isEmpty() && Arrays.asList(environment.getActiveProfiles()).contains("dev")) {
            resultMap.put(4L, "Body mass index");
            resultMap.put(3L, "weight");
        }

        logger.debug("Archetypes returned.");
        logger.debug(resultMap.toString());

        return resultMap;
    }

    @CachePut(ARCHETTYPES_MAPPINGS)
    public Map<String, Long> fetchArchetypesMapping() {
        logger.info("fetch arch mapp...");
        Map<String, Long> flipped = new HashMap<>();
        Map<Long, String> resultMap = getArchetypes();
        for (Map.Entry<Long, String> e : resultMap.entrySet()) {
            flipped.putIfAbsent(e.getValue(), e.getKey());   // or use put() to overwrite
        }

        return flipped;
    }

    @Cacheable(ARCHETTYPES)
    public Map<Long, String> getArchetypes() {
        logger.debug("getting arche...");
        return fetchArchetypes();
    }

    // Used by Composition Repository to identify the identifier of archetypes from archetypeID string.
    @Cacheable(ARCHETTYPES_MAPPINGS)
    public Map<String, Long> getArchetypesMapping() {
        logger.debug("getting arch mapping....");
        return fetchArchetypesMapping();
    }
}
