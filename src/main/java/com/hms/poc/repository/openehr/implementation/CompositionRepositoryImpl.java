package com.hms.poc.repository.openehr.implementation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.hms.poc.repository.openehr.CompositionRepository;
import com.hms.poc.service.openehr.KnowledgeCacheService;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import com.hms.poc.utilities.TimeProvider;
import com.nedap.archie.rm.composition.*;
import com.nedap.archie.rm.datastructures.*;
import com.nedap.archie.rm.datavalues.DvBoolean;
import com.nedap.archie.rm.datavalues.DvCodedText;
import com.nedap.archie.rm.datavalues.DvText;
import com.nedap.archie.rm.datavalues.encapsulated.DvMultimedia;
import com.nedap.archie.rm.datavalues.quantity.DvCount;
import com.nedap.archie.rm.datavalues.quantity.DvProportion;
import com.nedap.archie.rm.datavalues.quantity.DvQuantity;
import com.nedap.archie.rm.datavalues.quantity.datetime.DvDateTime;
import com.nedap.archie.rm.datavalues.quantity.datetime.DvDuration;
import com.nedap.archie.rm.datavalues.quantity.datetime.DvTime;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record1;
import org.jooq.impl.DSL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalQueries;
import java.util.Optional;

@Repository
public class CompositionRepositoryImpl implements CompositionRepository {
    private final DSLContext dsl;
    private final KnowledgeCacheService knowledgeCache;
    protected final TimeProvider timeProvider;
    private final Logger logger = LoggerFactory.getLogger(CompositionRepositoryImpl.class);

    public CompositionRepositoryImpl(
            DSLContext dsl,
            KnowledgeCacheService knowledgeCache,
            TimeProvider timeProvider) {
        this.dsl = dsl;
        this.timeProvider = timeProvider;
        this.knowledgeCache = knowledgeCache;
    }

    public Optional<Long> commit(Long ehrId, Composition composition) {
        logger.info("Inside Compositionrepo");
        logger.info(composition.toString());
        try {
            logger.info(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(composition));
        } catch (JsonProcessingException e) {
            logger.info("Error while trying to print composition object..  processing continues");
        }
        Optional<Long> compositionId = createComposition(ehrId);
        if(compositionId.isPresent()){
            logger.info("created composition");
            processComposition(composition, compositionId.get());
            return compositionId;
        }
        throw new InternalServerException("Error while creating composition");
    }

    private Optional<Long> createComposition(Long ehrIdValue){
        Field<Long> ehrId = DSL.field("ehr_id", Long.class);
        Field<Long> id = DSL.field("id", Long.class);

        Record1<Long> result = dsl.insertInto(DSL.table("ehr.composition"))
                .set(ehrId, ehrIdValue)
                .returningResult(id) // Retrieves the generated ID
                .fetchOne();

        return Optional.ofNullable(result.value1());
    }

    public void processComposition(Composition composition, Long compositionId) {
        for (ContentItem content : composition.getContent()) {
            processContentRecursively(content, compositionId, null);
        }
    }

    private void processContentRecursively(ContentItem content, Long compositionId, Long parentId) {
        if (content instanceof Observation) {
            // insert into contents table
            Optional<Long> contentId = insertCompositionContents(compositionId, "OBSERVATION", content.getArchetypeNodeId(), parentId);
            contentId.ifPresentOrElse(
                    id -> processObservationAttributes((Observation) content, compositionId, id),
                    () -> {
                        logger.error("Error while inserting into compositionContent.");
                        throw new InternalServerException("Error processing composition content.");
                    }
            );
        } else if (content instanceof Instruction) {
            Optional<Long> contentId = insertCompositionContents(compositionId, "INSTRUCTION", content.getArchetypeNodeId(), parentId);
            contentId.ifPresentOrElse(
                    id -> processInstructionAttributes((Instruction) content, compositionId, id),
                    () -> {
                        logger.error("Error while inserting into compositionContent.");
                        throw new InternalServerException("Error processing composition content.");
                    }
            );
        } else if (content instanceof Section) {
            Optional<Long> contentId = insertCompositionContents(compositionId, "SECTION", content.getArchetypeNodeId(), parentId);
            if (contentId.isEmpty()) {
                logger.error("Error while inserting into compositionContent.");
                throw new InternalServerException("Error processing composition content.");
            }
            for (ContentItem item : ((Section) content).getItems()) {
                processContentRecursively(item, compositionId, contentId.get());
            }
        } else {
            logger.error(String.format("HMS could not process content of instance type %s", content.getClass()));
            throw new InternalServerException("HMS could not process composition content");
        }

    }

    public void processObservationAttributes(Observation observation, Long compositionId, Long parentId){
        String archetypeId = observation.getArchetypeNodeId();

        for (Event event : observation.getData().getEvents()) {
            String eventName = event.getName().getValue(); // Unique event identifier
            DvDateTime time = null;

            if (event instanceof PointEvent<?>) {
                time = (DvDateTime) ((PointEvent<?>) event).getTime();
            } else if (event instanceof IntervalEvent<?>) {
                time = (DvDateTime) ((IntervalEvent<?>) event).getTime(); // Start time of interval
            }
            Optional<Long> contentId = insertCompositionContents(compositionId, "EVENT", event.getArchetypeNodeId(), parentId);
            if (contentId.isEmpty()) {
                logger.error("Error while inserting into compositionContent.");
                throw new InternalServerException("Error processing composition content.");
            }
            for (Item item : event.getData().getItems()) {
                processItem(compositionId, item, eventName, archetypeId, contentId.get(), time);
            }
        }
    }

    public void processInstructionAttributes(Instruction instruction, Long compositionId, Long parentId) {
        String archetypeId = instruction.getArchetypeNodeId();

        for (Activity activity : instruction.getActivities()) {
            String activityName = activity.getName().getValue();
            Optional<Long> contentId = insertCompositionContents(compositionId, "ACTIVITY", activity.getArchetypeNodeId(), parentId);
            if (contentId.isEmpty()) {
                logger.error("Error while inserting into compositionContent.");
                throw new InternalServerException("Error processing composition content.");
            }
            try {
                logger.info(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(activity.getTiming()));
            } catch (JsonProcessingException e) {
                logger.info("Error while trying to print composition object..  processing continues");
            }
            // To Do - store the activity timing.
            for (Item item : activity.getDescription().getItems()) {
                processItem(compositionId, item, activityName, archetypeId, contentId.get(), null);
            }
        }
    }

    private void processItem(Long compositionId, Item item, String itemName, String archetypeId, Long parentId, DvDateTime time) {
        if (item instanceof Cluster) {
            Cluster cluster = (Cluster) item;
            Optional<Long> contentId = insertCompositionContents(compositionId, "CLUSTER", cluster.getArchetypeNodeId(), parentId);
            if (contentId.isEmpty()) {
                logger.error("Error while inserting into compositionContent.");
                throw new InternalServerException("Error processing composition content.");
            }

            for (Item nestedItem : cluster.getItems()) {
                processItem(compositionId, nestedItem, itemName + "/" + cluster.getName().getValue(), archetypeId, contentId.get(), time);
            }
        } else if (item instanceof Element) {
            Element element = (Element) item;
            archetypeId = archetypeId + "/" + item.getArchetypeNodeId();
            String nodeId = itemName + item.getPath();  // Ensure event context is included
            //String nodePath = eventName + item.getName().getValue();
            String nodeName = item.getName().getValue();
            // Dynamic type handling
            //Double magnitude = null;
            //String unit = null;
            //String codedValue = null;
            //String codedTerminology = null;
            //String stringValue = null;
            //Boolean booleanValue = null;
            String terminology = null;
            String code = null;
            OffsetDateTime offsetTime = null;
            if (time != null) {
                offsetTime = OffsetDateTime.parse(time.getValue().toString(), DateTimeFormatter.ISO_DATE_TIME);
            }
            if (element.getValue() instanceof DvQuantity) {
                DvQuantity dvq = (DvQuantity) element.getValue();
                Double magnitude = dvq.getMagnitude();
                String unit = dvq.getUnits();
                insertMeasuredValues(parentId, archetypeId, nodeId, nodeName, terminology, code, magnitude, unit, null, offsetTime);
            } else if (element.getValue() instanceof DvCodedText) {
                DvCodedText dvc = (DvCodedText) element.getValue();
                String codedValue = dvc.getDefiningCode().getCodeString();
                String codedTerminology = dvc.getDefiningCode().getTerminologyId().getValue();
                insertCodedValues(parentId, archetypeId, nodeId, nodeName, terminology, code, codedTerminology, codedValue, null, offsetTime);
            } else if (element.getValue() instanceof DvText) {
                DvText dvt = (DvText) element.getValue();
                String stringValue = dvt.getValue();
                insertStringValues(parentId, archetypeId, nodeId, nodeName, terminology, code, stringValue, null, offsetTime);
            } else if (element.getValue() instanceof DvBoolean) {
                DvBoolean dvb = (DvBoolean) element.getValue();
                Boolean booleanValue = dvb.getValue();
                insertBooleanValues(parentId, archetypeId, nodeId, nodeName, terminology, code, booleanValue, null, offsetTime);
            } else if (element.getValue() instanceof DvProportion) {
                // assuming all proportions are percentages with denominator of 100.
                // To Do: consult and verify.
                DvProportion dvp = (DvProportion) element.getValue();
                Double magnitude = dvp.getNumerator();
                String unit = "percentage";
                insertMeasuredValues(parentId, archetypeId, nodeId, nodeName, terminology, code, magnitude, unit, "DvProportion storing numerator value and assuming always to have denominator 100.", offsetTime);
            } else if (element.getValue() instanceof DvMultimedia) {
                // saving the uri of the image as string.
                DvMultimedia dvm = (DvMultimedia) element.getValue();
                String stringValue = dvm.getUri().getValue().toString();
                insertStringValues(parentId, archetypeId, nodeId, nodeName, terminology, code, stringValue, "DvMultimedia - storing thr uri as string.", offsetTime);
            } else if (element.getValue() instanceof DvDuration) {
                // saving as coded value as it is repreented using ISO 8601 format.
                DvDuration dvd = (DvDuration) element.getValue();
                String codedValue = dvd.getValue().toString();
                String codedTerminology = "ISO_8601";
                logger.info(String.format("Duration - %s", codedValue));
                insertCodedValues(parentId, archetypeId, nodeId, nodeName, terminology, code, codedTerminology, codedValue, null, offsetTime);
            } else if (element.getValue() instanceof DvCount) {
                // save as measured value
                DvCount dvc = (DvCount) element.getValue();
                Double magnitude = Double.valueOf(dvc.getMagnitude());
                String unit = "count";
                insertMeasuredValues(parentId, archetypeId, nodeId, nodeName, terminology, code, magnitude, unit, "DvCount storing the count value as magnitude.", offsetTime);
            } else if (element.getValue() instanceof DvTime) {
                DvTime dvt = (DvTime) element.getValue();
                OffsetTime timeValue = OffsetTime.from(dvt.getValue());
                logger.info("DVTime");
                logger.info(timeValue.toString());
                insertTimeValues(parentId, archetypeId, nodeId, nodeName, terminology, code, null, timeValue, null, offsetTime);
            } else if (element.getValue() instanceof DvDateTime) {
                DvDateTime dvdt = (DvDateTime) element.getValue();
                LocalDate dateValue = dvdt.getValue().query(TemporalQueries.localDate());
                OffsetTime timeValue = OffsetTime.from(dvdt.getValue());
                logger.info("DVDateTime");
                logger.info(dateValue.toString());
                logger.info(timeValue.toString());
                insertTimeValues(parentId, archetypeId, nodeId, nodeName, terminology, code, dateValue, timeValue, null, offsetTime);
            } else {
                logger.info(String.format("HMS could not process %s of type %s.", nodeName, element.getValue()));
                    //throw new InternalServerException(String.format("HMS could not process %s of type %s.", nodeName, element.getValue()));
            }


           // insertObservation(compositionId, archetypeId, nodeName, nodePath, magnitude, unit, codedValue, codedTerminology, stringValue, booleanValue, OffsetDateTime.parse( time.getValue().toString(), DateTimeFormatter.ISO_DATE_TIME));
        }
    }

    private Optional<Long> insertCompositionContents(Long compositionId, String compositionType, String archetypeId, Long parentId ) {

        Field<Long> compIdF = DSL.field("composition_id", Long.class);
        Field<String> compTypeF = DSL.field("composition_type", String.class);
        Field<String> archetypeIdF = DSL.field("archetype_id", String.class);
        Field<Long> parentIdF = DSL.field("parent_id", Long.class);

        Field<Long> idF = DSL.field("id", Long.class);

        Record1<Long> result = dsl.insertInto(DSL.table("ehr.composition_contents"))
                .set(compIdF, compositionId)
                .set(compTypeF, compositionType)
                .set(archetypeIdF, archetypeId)
                .set(parentIdF, parentId)
                .returningResult(idF)
                .fetchOne();

        logger.info(String.format("stored a new comp content value at %s", result.value1()));
        return Optional.ofNullable(result.value1());

    }

    private Optional<Long> insertTimeValues(Long content_id,
                                               String archetypeId,
                                               String nodeId,
                                               String nodeName,
                                               String terminology,
                                               String code,
                                               LocalDate dateValue,
                                               OffsetTime timeValue,
                                               String hmsNotes,
                                               OffsetDateTime time) {

        Field<Long> contentIdF = DSL.field("content_id", Long.class);
        Field<String> archetypeIdF = DSL.field("archetype_id", String.class);
        Field<String> nodeNameF = DSL.field("node_name", String.class);
        Field<String> nodeIdF = DSL.field("node_id", String.class);
        Field<LocalDate> dateValueF = DSL.field("date_value", LocalDate.class);
        Field<OffsetTime> timeValueF = DSL.field("time_value", OffsetTime.class);
        Field<String> codeF = DSL.field("code", String.class);
        Field<String> terminologyF = DSL.field("terminology", String.class);
        Field<String> hmsNotesF = DSL.field("hms_notes", String.class);
        Field<OffsetDateTime> timeF = DSL.field("time", OffsetDateTime.class);

        Field<Long> idF = DSL.field("id", Long.class);

        Record1<Long> result = dsl.insertInto(DSL.table("ehr.time_value_elements"))
                .set(contentIdF, content_id)
                .set(archetypeIdF, archetypeId)
                .set(nodeNameF, nodeName)
                .set(nodeIdF, nodeId)
                .set(dateValueF, dateValue)
                .set(timeValueF, timeValue)
                .set(codeF, code)
                .set(terminologyF, terminology)
                .set(hmsNotesF, hmsNotes)
                .set(timeF, time)
                .returningResult(idF)
                .fetchOne();

        logger.info(String.format("stored a new bool value at %s", result.value1()));
        return Optional.ofNullable(result.value1());
    }

    private Optional<Long> insertBooleanValues(Long content_id,
                                              String archetypeId,
                                              String nodeId,
                                              String nodeName,
                                              String terminology,
                                              String code,
                                              Boolean boolValue,
                                              String hmsNotes,
                                              OffsetDateTime time) {

        Field<Long> contentIdF = DSL.field("content_id", Long.class);
        Field<String> archetypeIdF = DSL.field("archetype_id", String.class);
        Field<String> nodeNameF = DSL.field("node_name", String.class);
        Field<String> nodeIdF = DSL.field("node_id", String.class);
        Field<Boolean> boolValueF = DSL.field("boolean_value", Boolean.class);
        Field<String> codeF = DSL.field("code", String.class);
        Field<String> terminologyF = DSL.field("terminology", String.class);
        Field<String> hmsNotesF = DSL.field("hms_notes", String.class);
        Field<OffsetDateTime> timeF = DSL.field("time", OffsetDateTime.class);

        Field<Long> idF = DSL.field("id", Long.class);

        Record1<Long> result = dsl.insertInto(DSL.table("ehr.boolean_value_elements"))
                .set(contentIdF, content_id)
                .set(archetypeIdF, archetypeId)
                .set(nodeNameF, nodeName)
                .set(nodeIdF, nodeId)
                .set(boolValueF, boolValue)
                .set(codeF, code)
                .set(terminologyF, terminology)
                .set(hmsNotesF, hmsNotes)
                .set(timeF, time)
                .returningResult(idF)
                .fetchOne();

        logger.info(String.format("stored a new bool value at %s", result.value1()));
        return Optional.ofNullable(result.value1());
    }

    private Optional<Long> insertCodedValues(Long content_id,
                                              String archetypeId,
                                              String nodeId,
                                              String nodeName,
                                              String terminology,
                                              String code,
                                              String valueTerminology,
                                              String valueCode,
                                              String hmsNotes,
                                              OffsetDateTime time) {

        Field<Long> contentIdF = DSL.field("content_id", Long.class);
        Field<String> archetypeIdF = DSL.field("archetype_id", String.class);
        Field<String> nodeNameF = DSL.field("node_name", String.class);
        Field<String> nodeIdF = DSL.field("node_id", String.class);
        Field<String> codedTerminologyF = DSL.field("coded_terminology", String.class);
        Field<String> codedValueF = DSL.field("coded_value", String.class);
        Field<String> codeF = DSL.field("code", String.class);
        Field<String> terminologyF = DSL.field("terminology", String.class);
        Field<String> hmsNotesF = DSL.field("hms_notes", String.class);
        Field<OffsetDateTime> timeF = DSL.field("time", OffsetDateTime.class);

        Field<Long> idF = DSL.field("id", Long.class);

        Record1<Long> result = dsl.insertInto(DSL.table("ehr.coded_value_elements"))
                .set(contentIdF, content_id)
                .set(archetypeIdF, archetypeId)
                .set(nodeNameF, nodeName)
                .set(nodeIdF, nodeId)
                .set(codedTerminologyF, valueTerminology)
                .set(codedValueF, valueCode)
                .set(codeF, code)
                .set(terminologyF, terminology)
                .set(hmsNotesF, hmsNotes)
                .set(timeF, time)
                .returningResult(idF)
                .fetchOne();

        logger.info(String.format("stored a new coded value at %s", result.value1()));
        return Optional.ofNullable(result.value1());
    }

    private Optional<Long> insertStringValues(Long content_id,
                                                String archetypeId,
                                                String nodeId,
                                                String nodeName,
                                                String terminology,
                                                String code,
                                                String stringValue,
                                                String hmsNotes,
                                                OffsetDateTime time) {

        Field<Long> contentIdF = DSL.field("content_id", Long.class);
        Field<String> archetypeIdF = DSL.field("archetype_id", String.class);
        Field<String> nodeNameF = DSL.field("node_name", String.class);
        Field<String> nodeIdF = DSL.field("node_id", String.class);
        Field<String> stringValueF = DSL.field("string_value", String.class);
        Field<String> codeF = DSL.field("code", String.class);
        Field<String> terminologyF = DSL.field("terminology", String.class);
        Field<String> hmsNotesF = DSL.field("hms_notes", String.class);
        Field<OffsetDateTime> timeF = DSL.field("time", OffsetDateTime.class);

        Field<Long> idF = DSL.field("id", Long.class);

        Record1<Long> result = dsl.insertInto(DSL.table("ehr.string_value_elements"))
                .set(contentIdF, content_id)
                .set(archetypeIdF, archetypeId)
                .set(nodeNameF, nodeName)
                .set(nodeIdF, nodeId)
                .set(stringValueF, stringValue)
                .set(codeF, code)
                .set(terminologyF, terminology)
                .set(hmsNotesF, hmsNotes)
                .set(timeF, time)
                .returningResult(idF)
                .fetchOne();

        logger.info(String.format("stored a new string value at %s", result.value1()));
        return Optional.ofNullable(result.value1());
    }

    private Optional<Long> insertMeasuredValues(Long content_id,
                                                String archetypeId,
                                                String nodeId,
                                                String nodeName,
                                                String terminology,
                                                String code,
                                                Double magnitude,
                                                String unit,
                                                String hmsNotes,
                                                OffsetDateTime time) {

        Field<Long> contentIdF = DSL.field("content_id", Long.class);
        Field<String> archetypeIdF = DSL.field("archetype_id", String.class);
        Field<String> nodeNameF = DSL.field("node_name", String.class);
        Field<String> nodeIdF = DSL.field("node_id", String.class);
        Field<Double> magnitudeF = DSL.field("magnitude", Double.class);
        Field<String> unitF = DSL.field("unit", String.class);
        Field<String> codeF = DSL.field("code", String.class);
        Field<String> terminologyF = DSL.field("terminology", String.class);
        Field<String> hmsNotesF = DSL.field("hms_notes", String.class);
        Field<OffsetDateTime> timeF = DSL.field("time", OffsetDateTime.class);

        Field<Long> idF = DSL.field("id", Long.class);

        Record1<Long> result = dsl.insertInto(DSL.table("ehr.measured_value_elements"))
                .set(contentIdF, content_id)
                .set(archetypeIdF, archetypeId)
                .set(nodeNameF, nodeName)
                .set(nodeIdF, nodeId)
                .set(magnitudeF, magnitude)
                .set(unitF, unit)
                .set(codeF, code)
                .set(terminologyF, terminology)
                .set(hmsNotesF, hmsNotes)
                .set(timeF, time)
                .returningResult(idF)
                .fetchOne();

        logger.info(String.format("stored a new measured value at %s", result.value1()));
        return Optional.ofNullable(result.value1());
    }

    private void insertObservation(Long compositionId,
                                   String archetypeId,
                                   String nodeName,
                                   String nodePath,
                                   Double magnitude,
                                   String unit,
                                   String codedValue,
                                   String codedTerminology,
                                   String stringValue,
                                   Boolean booleanValue,
                                   OffsetDateTime time) {
        Field<Long> compId = DSL.field("composition_id", Long.class);
        Field<String> archetypeIdF = DSL.field("archetype_id", String.class);
        Field<String> nodeNameF = DSL.field("node_name", String.class);
        Field<String> nodePathF = DSL.field("node_path", String.class);
        Field<Double> magnitudeF = DSL.field("magnitude", Double.class);
        Field<String> unitF = DSL.field("unit", String.class);
        Field<String> codedValueF = DSL.field("coded_value", String.class);
        Field<String> codedTerminologyF = DSL.field("coded_terminology", String.class);
        Field<String> stringValueF = DSL.field("string_value", String.class);
        Field<Boolean> booleanValueF = DSL.field("boolean_value", Boolean.class);
        Field<OffsetDateTime> timeF = DSL.field("time", OffsetDateTime.class);

        dsl.insertInto(DSL.table("ehr.composition_observation"))
                .set(compId, compositionId)
                .set(archetypeIdF, archetypeId)
                .set(nodeNameF, nodeName)
                .set(nodePathF, nodePath)
                .set(magnitudeF,magnitude)
                .set(unitF, unit)
                .set(codedValueF, codedValue)
                .set(codedTerminologyF, codedTerminology)
                .set(stringValueF, stringValue)
                .set(booleanValueF, booleanValue)
                .set(timeF, time)
                .execute();
    }

}
