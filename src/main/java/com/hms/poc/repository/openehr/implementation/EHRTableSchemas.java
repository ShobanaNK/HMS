package com.hms.poc.repository.openehr.implementation;

import org.jooq.Field;
import org.jooq.Table;
import org.jooq.impl.DSL;

import java.time.OffsetDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import static org.jooq.impl.DSL.table;

public class EHRTableSchemas {

    static Table<?> compositionTable = table("ehr.composition");
    static Table<?> contentsTable = table("ehr.composition_contents");
    static Table<?> observationsTable = table("ehr.composition_observation");

    static Field<Long> idF = DSL.field("id", Long.class);

    static Field<String> templateIdF = DSL.field("template_id", String.class);

    static Field<Long> compIdF = DSL.field("composition_id", Long.class);
    static Field<String> compTypeF = DSL.field("composition_type", String.class);
    static Field<String> archetypeIdF = DSL.field("archetype_id", String.class);
    static Field<String> nodeIdF = DSL.field("node_id", String.class);
    static Field<Integer> memberIndexF = DSL.field("member_index", Integer.class);
    static Field<Long> parentIdF = DSL.field("parent_id", Long.class);
    static Field<OffsetDateTime> timeF = DSL.field("time", OffsetDateTime.class);

    static Field<Long> idCF = DSL.field("ehr.composition_contents.id", Long.class);

    static Field<Long> contentIdF = DSL.field("content_id", Long.class);
    static Field<Double> magnitudeF = DSL.field("magnitude", Double.class);
    static Field<String> unitF = DSL.field("unit", String.class);
    static Field<Double> numeratorF = DSL.field("numerator", Double.class);
    static Field<Double> denominatorF = DSL.field("denominator", Double.class);
    static Field<String> codedValueF = DSL.field("code", String.class);
    static Field<String> codedTerminologyF = DSL.field("terminology", String.class);
    static Field<String> stringValueF = DSL.field("string_value", String.class);
    static Field<Boolean> booleanValueF = DSL.field("boolean_value", Boolean.class);

    static Field<OffsetDateTime> deletedOnF = DSL.field("deleted_on", OffsetDateTime.class);

    static List<String> nonObservationElements = Arrays.asList(idCF.getName(), parentIdF.getName(), nodeIdF.getName());

    record ContentMap(Map<String, Object> resultMap,
                      List<ContentMap> children) {};
}
