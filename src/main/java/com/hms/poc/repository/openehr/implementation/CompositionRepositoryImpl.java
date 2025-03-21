package com.hms.poc.repository.openehr.implementation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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
import com.nedap.archie.rm.generic.PartyIdentified;
import org.jooq.DSLContext;
import org.jooq.Field;
import org.jooq.Record1;
import org.jooq.Records;
import org.jooq.impl.DSL;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.OffsetTime;
import java.time.format.DateTimeFormatter;
import java.time.temporal.TemporalQueries;
import java.util.*;
import java.util.stream.Collectors;

import static com.hms.poc.repository.openehr.implementation.EHRTableSchemas.*;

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
        OffsetDateTime offsetTime =  OffsetDateTime.parse(composition.getContext().getStartTime().getValue().toString(), DateTimeFormatter.ISO_DATE_TIME);
        Optional<Long> compositionId = createComposition(ehrId, composition.getArchetypeDetails().getTemplateId().getValue(), offsetTime, ((PartyIdentified) composition.getComposer()).getName(), composition.getTerritory().getCodeString(),composition.getTerritory().getTerminologyId().getValue());


        if(compositionId.isPresent()){
            logger.info("created composition");
            processComposition(composition, compositionId.get());
            return compositionId;
        }
        throw new InternalServerException("Error while creating composition");
    }

    private Optional<Long> createComposition(Long ehrIdValue, String templateId, OffsetDateTime contextStartTime, String composerName, String territoryCode, String territoryTerminology){
        Field<Long> ehrId = DSL.field("ehr_id", Long.class);
        //Field<String> nodeIdF = DSL.field("node_id", String.class);
        Field<Long> id = DSL.field("id", Long.class);
        Field<String> templateIdF = DSL.field("template_id", String.class);
        Field<OffsetDateTime> contextStartTimeF = DSL.field("context_start_time", OffsetDateTime.class);
        Field<String> composerNameF = DSL.field("composer_name", String.class);
        Field<String> territoryCodeF = DSL.field("territory_code", String.class);
        Field<String> territoryTerminologyF = DSL.field("territory_terminology", String.class);

        Record1<Long> result = dsl.insertInto(DSL.table("ehr.composition"))
                .set(ehrId, ehrIdValue)
                .set(templateIdF, templateId)
                //.set(nodeIdF, nodeId)
                .set(contextStartTimeF, contextStartTime)
                .set(composerNameF, composerName)
                .set(territoryTerminologyF, territoryTerminology)
                .set(territoryCodeF, territoryCode)
                .returningResult(id) // Retrieves the generated ID
                .fetchOne();

        return Optional.ofNullable(result.value1());
    }

    public void processComposition(Composition composition, Long compositionId) {
        Optional<Long> contentId = insertCompositionContents(compositionId, "COMPOSITION", composition.getArchetypeNodeId(), getNodeIdFromName(composition.getNameAsString()), null, null, null);
        Map<String, Integer> contentCount = new HashMap<>();
        for (ContentItem content : composition.getContent()) {
            String nodeName = content.getNameAsString();
            processContentRecursively(content,
                    compositionId,
                    contentCount.getOrDefault(nodeName, null),
                    contentId.orElseThrow());
            contentCount.put(nodeName, contentCount.getOrDefault(nodeName, 0) + 1);
        }
    }

    private void processContentRecursively(ContentItem content, Long compositionId, Integer index, Long parentId) {
        String nodeId = getNodeIdFromName(content.getNameAsString());
        if (content instanceof Observation) {
            // insert into contents table
            Optional<Long> contentId = insertCompositionContents(compositionId, "OBSERVATION", content.getArchetypeNodeId(), nodeId, index, parentId, null);
            contentId.ifPresentOrElse(
                    id -> processObservationAttributes((Observation) content, compositionId, id),
                    () -> {
                        logger.error("Error while inserting into compositionContent.");
                        throw new InternalServerException("Error processing composition content.");
                    }
            );
        } else if (content instanceof Instruction) {
            Optional<Long> contentId = insertCompositionContents(compositionId, "INSTRUCTION", content.getArchetypeNodeId(), nodeId, index, parentId, null);
            contentId.ifPresentOrElse(
                    id -> processInstructionAttributes((Instruction) content, compositionId, id),
                    () -> {
                        logger.error("Error while inserting into compositionContent.");
                        throw new InternalServerException("Error processing composition content.");
                    }
            );
        } else if (content instanceof Section) {
            Optional<Long> contentId = insertCompositionContents(compositionId, "SECTION", content.getArchetypeNodeId(), nodeId, index, parentId, null);
            if (contentId.isEmpty()) {
                logger.error("Error while inserting into compositionContent.");
                throw new InternalServerException("Error processing composition content.");
            }
            Map<String, Integer> sectionCount = new HashMap<>();
            for (ContentItem item : ((Section) content).getItems()) {
                //processContentRecursively(item, compositionId, index, contentId.get());
                String nodeName = item.getNameAsString();
                processContentRecursively(item, compositionId, sectionCount.getOrDefault(nodeName, null), contentId.get());
                sectionCount.put(nodeName, sectionCount.getOrDefault(nodeName, 0) + 1);
                //sectionIndex++;
            }
        } else {
            logger.error(String.format("HMS could not process content of instance type %s", content.getClass()));
            throw new InternalServerException("HMS could not process composition content");
        }

    }

    public void processObservationAttributes(Observation observation, Long compositionId, Long parentId){
        String archetypeId = observation.getArchetypeNodeId();
        Integer eventIndex = 0;
        for (Event event : observation.getData().getEvents()) {

            String eventName = event.getName().getValue(); // Unique event identifier
            String nodeId = getNodeIdFromName(eventName);
            DvDateTime time = null;

            if (event instanceof PointEvent<?>) {
                time = (DvDateTime) ((PointEvent<?>) event).getTime();
            } else if (event instanceof IntervalEvent<?>) {
                time = (DvDateTime) ((IntervalEvent<?>) event).getTime(); // Start time of interval
            }
            OffsetDateTime offsetTime =  OffsetDateTime.parse(time.getValue().toString(), DateTimeFormatter.ISO_DATE_TIME);
            Optional<Long> contentId = insertCompositionContents(compositionId, "EVENT", event.getArchetypeNodeId(), nodeId, eventIndex, parentId, offsetTime);
            if (contentId.isEmpty()) {
                logger.error("Error while inserting into compositionContent.");
                throw new InternalServerException("Error processing composition content.");
            }
            Map<String, Integer> itemCount = new HashMap<>();
            for (Item item : event.getData().getItems()) {
                //processItem(compositionId, item, null, contentId.get(), time);
                String nodeName = item.getNameAsString();
                processItem(compositionId, item, archetypeId, itemCount.getOrDefault(nodeName, null), contentId.get(), time);
                itemCount.put(nodeName, itemCount.getOrDefault(nodeName, 0) + 1);
            }
            eventIndex++;
        }
    }

    public void processInstructionAttributes(Instruction instruction, Long compositionId, Long parentId) {
        String archetypeId = instruction.getArchetypeNodeId();
        Integer activityIndex = 0;
        for (Activity activity : instruction.getActivities()) {
            String activityName = activity.getName().getValue();
            String nodeId = getNodeIdFromName(activityName);
            Optional<Long> contentId = insertCompositionContents(compositionId, "ACTIVITY", activity.getArchetypeNodeId(), nodeId, activityIndex, parentId, null);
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
            Map<String, Integer> itemCount = new HashMap<>();
            for (Item item : activity.getDescription().getItems()) {
                //processItem(compositionId, item, null, contentId.get(), null);
                String nodeName = item.getNameAsString();
                processItem(compositionId, item, archetypeId, itemCount.getOrDefault(nodeName, null), contentId.get(), null);
                itemCount.put(nodeName, itemCount.getOrDefault(nodeName, 0) + 1);
            }
            activityIndex++;
        }
    }

    private void processItem(Long compositionId, Item item, String parentArchetypeID, Integer index, Long parentId, DvDateTime time) {
        String archetypeId = item.getArchetypeNodeId();
        String nodeName = item.getName().getValue();
        String nodeId = getNodeIdFromName(item.getNameAsString()); //String.valueOf(item.getUid());
        if (item instanceof Cluster) {
            Cluster cluster = (Cluster) item;

            Optional<Long> contentId = insertCompositionContents(compositionId, "CLUSTER", cluster.getArchetypeNodeId(), nodeId, index, parentId, null);
            if (contentId.isEmpty()) {
                logger.error("Error while inserting into compositionContent.");
                throw new InternalServerException("Error processing composition content.");
            }
            Map<String, Integer> itemCount = new HashMap<>();
            for (Item nestedItem : cluster.getItems()) {
                //processItem(compositionId, nestedItem, clusterIndex, contentId.get(), time);
                String nestedNodeName = nestedItem.getNameAsString();
                processItem(compositionId, nestedItem, archetypeId, itemCount.getOrDefault(nestedNodeName, null), contentId.get(), time);
                itemCount.put(nestedNodeName, itemCount.getOrDefault(nestedNodeName, 0) + 1);
            }
        } else if (item instanceof Element) {
            Optional<Long> contentId = insertCompositionContents(compositionId, "ELEMENT", archetypeId, nodeId, index, parentId, null);
            if (contentId.isEmpty()) {
                logger.error("Error while inserting into compositionContent.");
                throw new InternalServerException("Error processing composition content.");
            }
            Element element = (Element) item;

            // Dynamic type handling
            Double magnitude = null;
            String unit = null;
            String codedValue = null;
            String codedTerminology = null;
            String stringValue = null;
            Boolean booleanValue = null;
            LocalDate dateValue = null;
            OffsetTime timeValue = null;
            String hmsNotes = null;
            Double numerator = null;
            Double denominator = null;
            //String terminology = null;
            //String code = null;
            OffsetDateTime offsetTime = null;
            if (time != null) {
                offsetTime = OffsetDateTime.parse(time.getValue().toString(), DateTimeFormatter.ISO_DATE_TIME);
            }
            if (element.getValue() instanceof DvQuantity) {
                DvQuantity dvq = (DvQuantity) element.getValue();
                magnitude = dvq.getMagnitude();
                unit = dvq.getUnits(); // look up for standar units code and store as code in db.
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
                numerator = dvp.getNumerator();
                denominator = dvp.getDenominator();
                hmsNotes = "DvProportion storing numerator value and assuming always to have denominator 100.";
            } else if (element.getValue() instanceof DvMultimedia) {
                // saving the uri of the image as string.
                DvMultimedia dvm = (DvMultimedia) element.getValue();
                stringValue = dvm.getUri().getValue().toString();
                hmsNotes = "DvMultimedia - storing thr uri as string.";
            } else if (element.getValue() instanceof DvDuration) {
                // saving as coded value as it is repreented using ISO 8601 format.
                DvDuration dvd = (DvDuration) element.getValue();
                codedValue = dvd.getValue().toString();
                codedTerminology = "ISO_8601";
                logger.info(String.format("Duration - %s", codedValue));
            } else if (element.getValue() instanceof DvCount) {
                // save as measured value
                DvCount dvc = (DvCount) element.getValue();
                magnitude = Double.valueOf(dvc.getMagnitude());
                unit = "count";
                hmsNotes = "DvCount storing the count value as magnitude.";
            } else if (element.getValue() instanceof DvTime) {
                DvTime dvt = (DvTime) element.getValue();
                timeValue = OffsetTime.from(dvt.getValue());
                logger.info("DVTime");
                logger.info(timeValue.toString());
            } else if (element.getValue() instanceof DvDateTime) {
                DvDateTime dvdt = (DvDateTime) element.getValue();
                dateValue = dvdt.getValue().query(TemporalQueries.localDate());
                timeValue = OffsetTime.from(dvdt.getValue());
                logger.info("DVDateTime");
                logger.info(dateValue.toString());
                logger.info(timeValue.toString());
            } else {
                logger.info(String.format("HMS could not process %s of type %s.", nodeName, element.getValue()));
                    //throw new InternalServerException(String.format("HMS could not process %s of type %s.", nodeName, element.getValue()));
            }


            insertObservation(contentId.get(), parentArchetypeID + '/' + archetypeId, magnitude, unit, numerator, denominator, codedValue, codedTerminology, stringValue, booleanValue, dateValue, timeValue, hmsNotes);  //,offsetTime);
        } else {
            logger.info(String.format("HMS could not process item %s of type %s.", item.getName(), item.getClass()));
            //throw new InternalServerException(String.format("HMS could not process %s of type %s.", nodeName, element.getValue()));
        }
    }

    // TO Do - handle it by parsing the template while upload
    private String getNodeIdFromName(String nodeName) {
        return nodeName.replaceAll("[\u2080-\u2089]", "") // Remove all subscripts
                        .replaceAll("[^a-zA-Z0-9]+", "_") // Remove all except alphabets and numbers
                        .toLowerCase();
    }

//    private Optional<Long> insertCompositionContents(Long compositionId, String compositionType, String archetypeId, String nodeId, Integer index, Long parentId ) {
//
//        Field<Long> compIdF = DSL.field("composition_id", Long.class);
//        Field<String> compTypeF = DSL.field("composition_type", String.class);
//        Field<String> archetypeIdF = DSL.field("archetype_id", String.class);
//        Field<String> nodeIdF = DSL.field("node_id", String.class);
//        Field<Integer> memberIndexF = DSL.field("member_index", Integer.class);
//        Field<Long> parentIdF = DSL.field("parent_id", Long.class);
//
//        Field<Long> idF = DSL.field("id", Long.class);
//
//        Record1<Long> result = dsl.insertInto(DSL.table("ehr.composition_contents"))
//                .set(compIdF, compositionId)
//                .set(compTypeF, compositionType)
//                .set(archetypeIdF, archetypeId)
//                .set(nodeIdF, nodeId)
//                .set(memberIndexF, index)
//                .set(parentIdF, parentId)
//                .returningResult(idF)
//                .fetchOne();
//
//        logger.info(String.format("stored a new comp content value at %s", result.value1()));
//        return Optional.ofNullable(result.value1());
//
//    }

    private Optional<Long> insertCompositionContents(Long compositionId, String compositionType, String archetypeId, String nodeId, Integer index, Long parentId, OffsetDateTime time ) {

        Field<Long> compIdF = DSL.field("composition_id", Long.class);
        Field<String> compTypeF = DSL.field("composition_type", String.class);
        Field<String> archetypeIdF = DSL.field("archetype_id", String.class);
        Field<String> nodeIdF = DSL.field("node_id", String.class);
        Field<Integer> memberIndexF = DSL.field("member_index", Integer.class);
        Field<Long> parentIdF = DSL.field("parent_id", Long.class);
        Field<OffsetDateTime> timeF = DSL.field("time", OffsetDateTime.class);

        Field<Long> idF = DSL.field("id", Long.class);

        Record1<Long> result = dsl.insertInto(DSL.table("ehr.composition_contents"))
                .set(compIdF, compositionId)
                .set(compTypeF, compositionType)
                .set(archetypeIdF, archetypeId)
                .set(nodeIdF, nodeId)
                .set(memberIndexF, index)
                .set(parentIdF, parentId)
                .set(timeF, time)
                .returningResult(idF)
                .fetchOne();

        logger.info(String.format("stored a new comp content value at %s", result.value1()));
        return Optional.ofNullable(result.value1());

    }

    private Optional<Long> insertObservation(Long contentId,
                                             String archetypeId,
                                             Double magnitude,
                                             String unit,
                                             Double numerator,
                                             Double denominator,
                                             String codedValue,
                                             String codedTerminology,
                                             String stringValue,
                                             Boolean booleanValue,
                                             LocalDate dateValue,
                                             OffsetTime timeValue,
                                             String hmsNotes/*,
                                             OffsetDateTime time*/) {
        Field<Long> contentIdF = DSL.field("content_id", Long.class);
        Field<String> archetypeIdF = DSL.field("archetype_id", String.class);
        Field<Double> magnitudeF = DSL.field("magnitude", Double.class);
        Field<String> unitF = DSL.field("unit", String.class);
        Field<Double> numeratorF = DSL.field("numerator", Double.class);
        Field<Double> denominatorF = DSL.field("denominator", Double.class);
        Field<String> codedValueF = DSL.field("code", String.class);
        Field<String> codedTerminologyF = DSL.field("terminology", String.class);
        Field<String> stringValueF = DSL.field("string_value", String.class);
        Field<Boolean> booleanValueF = DSL.field("boolean_value", Boolean.class);
        Field<LocalDate> dateValueF = DSL.field("date_value", LocalDate.class);
        Field<OffsetTime> timeValueF = DSL.field("time_value", OffsetTime.class);
        Field<String> hmsNotesF = DSL.field("hms_notes", String.class);
       // Field<OffsetDateTime> timeF = DSL.field("event_time", OffsetDateTime.class);

        Field<Long> idF = DSL.field("id", Long.class);

        Record1<Long> result = dsl.insertInto(DSL.table("ehr.composition_observation"))
                .set(contentIdF, contentId)
                .set(archetypeIdF, archetypeId)
                .set(magnitudeF,magnitude)
                .set(unitF, unit)
                .set(numeratorF, numerator)
                .set(denominatorF, denominator)
                .set(codedValueF, codedValue)
                .set(codedTerminologyF, codedTerminology)
                .set(stringValueF, stringValue)
                .set(booleanValueF, booleanValue)
                .set(dateValueF, dateValue)
                .set(timeValueF, timeValue)
                .set(hmsNotesF, hmsNotes)
               // .set(timeF, time)
                .returningResult(idF)
                .fetchOne();

        logger.info(String.format("stored a new observation with id %s", result.value1()));
        return Optional.ofNullable(result.value1());
    }

    @Override
    public String read(Long compId) {

        try {

            Map<String, Object> allElementMap = new HashMap<String, Object>();

            Map<String, Object> compMap = dsl.selectFrom(compositionTable)
                    .where(idF.eq(compId))
                    .fetchOne()
                    .intoMap();

            // To Do: find better way
            String parentNodeIdValue = dsl.select(nodeIdF)
                    .from(contentsTable)
                    .where(compIdF.eq(compId))
                    .and(parentIdF.isNull())
                    .fetchOneInto(String.class);

            Map<String, Object> otherCompMap = compMap.entrySet()
                    .stream()
                    .filter(entry -> entry.getValue() != null)
                    .filter(entry -> entry.getKey().startsWith("territory_") || entry.getKey().startsWith("composer_"))
                    .collect(Collectors.toMap(
                            entry -> parentNodeIdValue + "/" + entry.getKey().replaceFirst("_", "|")
                            , Map.Entry::getValue)
                    );

            Map<String, Object> contextMap = compMap.entrySet()
                    .stream()
                    .filter(entry -> entry.getValue() != null)
                    .filter(entry -> entry.getKey().startsWith("context_"))
                    .collect(Collectors.toMap(
                            entry -> parentNodeIdValue + "/" + entry.getKey().replaceFirst("_", "/")
                            , Map.Entry::getValue)
                    );


            List<ContentMap> hierarchy =
            dsl.select(idCF, parentIdF, nodeIdF, magnitudeF, unitF, numeratorF, denominatorF, codedValueF, codedTerminologyF, stringValueF, booleanValueF)
                    .from(contentsTable)
                    .leftOuterJoin(observationsTable)
                    .on(idCF.eq(contentIdF))
                    .where(compIdF.eq(compId))// Join condition
                    .orderBy(idCF)
                    .collect(Records.intoHierarchy(
                            r -> r.value1(),
                            r -> r.value2(),
                            r -> new ContentMap(r.intoMap(), new ArrayList<>()),
                            (p, c) -> p.children().add(c)//p.children().put(c.nodeId(), c)
                    ));

            System.out.println(hierarchy);
            Map<String, Object> jsonStructure =  convertToJsonStructure(null, hierarchy);


            //allElementMap.putAll(contextMap);
            allElementMap.putAll(otherCompMap);
            allElementMap.putAll(jsonStructure);


            ObjectMapper objectMapper = new ObjectMapper();
            objectMapper.registerModule(new JavaTimeModule());
            String json = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(allElementMap);
            System.out.println(json);
            return json;

        } catch (Exception e) {
            logger.info("error while building composition from database.");
            e.printStackTrace();
            throw new InternalServerException("error while building composition from database.");
        }
    }

    public Map<String, Object> convertToJsonStructure(String parentString,List<ContentMap> contents) {
        Map<String, Object> result = new LinkedHashMap<>();

        Map <String, Integer> cCnt = new HashMap<>();
        for (ContentMap content : contents) {
            Integer memIndex = null;
            String contentNodeId = (String) content.resultMap().get(nodeIdF.getName());
            System.out.println(contentNodeId);
            if(cCnt.containsKey(contentNodeId)) {
                memIndex = cCnt.get(contentNodeId);
            }
            String newKey = contentNodeId;
            if(memIndex != null) {
                newKey = newKey + ":" + memIndex;
            }
            if (parentString != null) {
                newKey = parentString + "/" + newKey;
            }


            if (content.children().isEmpty()) {
                final String keyPrefix = newKey;
                //result.put(newKey, null);
                Map<String, Object> observationMap = content.resultMap().entrySet()
                        .stream()
                        .filter(entry -> entry.getValue() != null)
                        .filter(entry -> !nonObservationElements.contains(entry.getKey()) )
                        .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));

                // Print the cleaned map
                System.out.println("Filtered Map: " + observationMap);

                observationMap.forEach( (key, value) -> {
                    if (key.matches("[a-z]+_value")) {
                        result.put(keyPrefix, value);
                    } else {
                        result.put(keyPrefix + '|' + key, value);
                    }
                });



            } else {
                result.putAll(convertToJsonStructure(newKey, content.children()));
            }

            cCnt.put(contentNodeId, cCnt.getOrDefault(contentNodeId, 0) + 1);
        }
        return result;
    }

    @Override
    public String getTemplateId(Long compId) {
        String templateId = dsl.select(templateIdF)
                .from(compositionTable)
                .where(idF.eq(compId))
                .fetchOneInto(String.class);

        return templateId;
    }


    /*private Optional<Long> insertTimeValues(Long content_id,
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
    }*/



}
