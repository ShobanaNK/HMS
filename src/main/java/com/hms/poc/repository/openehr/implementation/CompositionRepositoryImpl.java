package com.hms.poc.repository.openehr.implementation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.hms.poc.repository.openehr.CompositionRepository;
import com.hms.poc.service.openehr.KnowledgeCacheService;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import com.hms.poc.utilities.TimeProvider;
import com.nedap.archie.rm.composition.Composition;
import com.nedap.archie.rm.composition.ContentItem;
import com.nedap.archie.rm.composition.Observation;
import com.nedap.archie.rm.composition.Section;
import com.nedap.archie.rm.datastructures.*;
import com.nedap.archie.rm.datavalues.DvBoolean;
import com.nedap.archie.rm.datavalues.DvCodedText;
import com.nedap.archie.rm.datavalues.DvText;
import com.nedap.archie.rm.datavalues.encapsulated.DvMultimedia;
import com.nedap.archie.rm.datavalues.quantity.DvProportion;
import com.nedap.archie.rm.datavalues.quantity.DvQuantity;
import com.nedap.archie.rm.datavalues.quantity.datetime.DvDateTime;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record1;
import org.jooq.impl.DSL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.time.OffsetDateTime;
import java.time.format.DateTimeFormatter;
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
            processObservationRecursively(content, compositionId);
        }
    }

    private void processObservationRecursively(ContentItem content, Long compositionId) {
        if (content instanceof Observation) {
            processObservationAttributes((Observation) content, compositionId);
        } else if (content instanceof Section) {
            for (ContentItem item : ((Section) content).getItems()) {
                processObservationRecursively(item, compositionId);
            }
        } else {
            logger.error(String.format("HMS could not process content of instance type %s", content.getClass()));
            throw new InternalServerException("HMS could not process composition content");
        }
    }

    public void processObservationAttributes(Observation observation, Long compositionId){
        String archetypeId = observation.getArchetypeNodeId();

        for (Event event : observation.getData().getEvents()) {
            String eventName = event.getName().getValue(); // Unique event identifier
            DvDateTime time = null;

            if (event instanceof PointEvent<?>) {
                time = (DvDateTime) ((PointEvent<?>) event).getTime();
            } else if (event instanceof IntervalEvent<?>) {
                time = (DvDateTime) ((IntervalEvent<?>) event).getTime(); // Start time of interval
            }

            for (Item item : event.getData().getItems()) {
                processItem(item, eventName, archetypeId, compositionId, time);
            }
        }
    }

    private void processItem(Item item, String eventName, String archetypeId, Long compositionId, DvDateTime time) {
        if (item instanceof Cluster) {
            Cluster cluster = (Cluster) item;
            for (Item nestedItem : cluster.getItems()) {
                processItem(nestedItem, eventName + "/" + cluster.getName().getValue(), archetypeId, compositionId, time);
            }
        } else if (item instanceof Element) {
            Element element = (Element) item;
            String nodePath = eventName + item.getPath();  // Ensure event context is included
            String nodeName = item.getName().getValue();
            // Dynamic type handling
            Double magnitude = null;
            String unit = null;
            String codedValue = null;
            String codedTerminology = null;
            String stringValue = null;
            Boolean booleanValue = null;

            if (element.getValue() instanceof DvQuantity) {
                DvQuantity dvq = (DvQuantity) element.getValue();
                magnitude = dvq.getMagnitude();
                unit = dvq.getUnits();
            } else if (element.getValue() instanceof DvCodedText) {
                DvCodedText dvc = (DvCodedText) element.getValue();
                codedValue = dvc.getDefiningCode().getCodeString();
                codedTerminology = dvc.getDefiningCode().getTerminologyId().getValue();
            } else if (element.getValue() instanceof DvText) {
                DvText dvt = (DvText) element.getValue();
                stringValue = dvt.getValue();
            } else if (element.getValue() instanceof DvBoolean) {
                DvBoolean dvb = (DvBoolean) element.getValue();
                booleanValue = dvb.getValue();
            } else if (element.getValue() instanceof DvProportion) {
                // assuming all proportions are percentages with denominator of 100.
                // To Do: consult and verify.
                DvProportion dvp = (DvProportion) element.getValue();
                magnitude = dvp.getNumerator();
                unit = "percentage";
            } else if (element.getValue() instanceof DvMultimedia) {
                // saving the uri of the image as string.
                DvMultimedia dvm = (DvMultimedia) element.getValue();
                stringValue = dvm.getUri().getValue().toString();

            } else {
                    throw new InternalServerException(String.format("HMS could not process %s of type %s.", nodeName, element.getValue()));
            }

            logger.info(compositionId.toString());
            logger.info(archetypeId);
            logger.info(nodePath);
            if (magnitude != null) logger.info(magnitude.toString());
            logger.info(unit);
            logger.info(codedValue);
            logger.info(codedTerminology);
            logger.info(stringValue);
            if (booleanValue!= null) logger.info(booleanValue.toString());
            logger.info(time.toString());

            insertObservation(compositionId, archetypeId, nodeName, nodePath, magnitude, unit, codedValue, codedTerminology, stringValue, booleanValue, OffsetDateTime.parse( time.getValue().toString(), DateTimeFormatter.ISO_DATE_TIME));
        }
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
