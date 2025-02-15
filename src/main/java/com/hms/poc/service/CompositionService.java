package com.hms.poc.service;

import com.hms.poc.repository.openehr.CompositionRepository;
import com.hms.poc.service.openehr.KnowledgeCacheService;
import com.hms.poc.service.openehr.ValidationService;
import com.hms.poc.utilities.Exceptions.HMSBadParams;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import com.hms.poc.utilities.SystemService;
import com.hms.poc.utilities.openehr.UuidGenerator;
import com.nedap.archie.rm.changecontrol.OriginalVersion;
import com.nedap.archie.rm.composition.Composition;
import com.nedap.archie.rm.ehr.VersionedComposition;
import com.nedap.archie.rm.generic.Attestation;
import com.nedap.archie.rm.generic.AuditDetails;
import com.nedap.archie.rm.generic.RevisionHistory;
import com.nedap.archie.rm.generic.RevisionHistoryItem;
import com.nedap.archie.rm.support.identification.ObjectVersionId;
import com.nedap.archie.rm.support.identification.UIDBasedId;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import jakarta.annotation.Nullable;
import org.ehrbase.openehr.sdk.response.dto.ehrscape.CompositionFormat;
import org.ehrbase.openehr.sdk.serialisation.flatencoding.FlatFormat;
import org.ehrbase.openehr.sdk.serialisation.flatencoding.FlatJasonProvider;
import org.ehrbase.openehr.sdk.serialisation.jsonencoding.CanonicalJson;
import org.ehrbase.openehr.sdk.serialisation.xmlencoding.CanonicalXML;
import org.ehrbase.openehr.sdk.webtemplate.templateprovider.TemplateProvider;
import org.openehr.schemas.v1.OPERATIONALTEMPLATE;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.ehrbase.openehr.sdk.webtemplate.model.WebTemplate;
import org.ehrbase.openehr.sdk.webtemplate.templateprovider.TemplateProvider;

/**
 * {@link CompositionService} implementation.
 */
@Service
public class CompositionService {

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private final ValidationService validationService;
    private final KnowledgeCacheService knowledgeCacheService;
    //private final EhrService ehrService;

    private final CompositionRepository compositionRepository;
    //private final ItemTagRepository itemTagRepository;

    private final SystemService systemService;

    public CompositionService(
            KnowledgeCacheService knowledgeCacheService,
            ValidationService validationService,
            //EhrService ehrService,
            SystemService systemService,
            CompositionRepository compositionRepository){
           // ItemTagRepository itemTagRepository) {

        this.validationService = validationService;
        //this.ehrService = ehrService;
        this.knowledgeCacheService = knowledgeCacheService;
        this.compositionRepository = compositionRepository;
        //this.itemTagRepository = itemTagRepository;
        this.systemService = systemService;
    }


    public Optional<UUID> create(UUID ehrId, Composition objData, UUID contribution, UUID audit) {
        UUID compositionId = createInternal(ehrId, objData, contribution, audit);
        return Optional.of(compositionId);
    }


    public Optional<UUID> create(UUID ehrId, Composition objData) {
        UUID compositionId = createInternal(ehrId, objData, null, null);
        return Optional.of(compositionId);
    }

    /**
     * Creation of a new composition. With optional custom contribution, or one will be created.
     *
     * @param ehrId          ID of EHR
     * @param composition    RMObject instance of the given Composition to be created
     * @param contributionId NULL if is not needed, or ID of given custom contribution
     * @param audit
     * @return ID of created composition
     * @throws InternalServerException when creation failed
     */
    private UUID createInternal(UUID ehrId, Composition composition, UUID contributionId, UUID audit) {

        // pre-step: check for existing and modifiable ehr
       // ehrService.checkEhrExistsAndIsModifiable(ehrId);

        // pre-step: validate
        try {
            validationService.check(composition);

        }  catch (Exception e) {
            throw new InternalServerException(e.toString());
        }

        final ObjectVersionId objectVersionId = checkOrConstructObjectVersionId(composition.getUid());

        composition.setUid(objectVersionId);
        // actual creation
        final UUID compositionId = extractUid(objectVersionId);

        compositionRepository.commit(ehrId, composition, contributionId, audit);

        logger.debug("Composition created: id={}", compositionId);

        return compositionId;
    }

    private ObjectVersionId checkOrConstructObjectVersionId(@Nullable UIDBasedId uid) {
        if (uid == null) {
            return buildObjectVersionId(UuidGenerator.randomUUID(), 1, systemService);

        } else if (uid instanceof ObjectVersionId objectVersionId) {

            if (!"1".equals(objectVersionId.getVersionTreeId().getValue())) {
                throw new HMSBadParams(
                        "Provided Id %s has a invalid Version. Expect Version 1".formatted(uid));
            }

            if (!Objects.equals(
                    systemService.getSystemId(),
                    objectVersionId.getCreatingSystemId().getValue())) {
                throw new HMSBadParams("Mismatch of creating_system_id: %s !=: %s"
                        .formatted(objectVersionId.getCreatingSystemId().getValue(), systemService.getSystemId()));
            }
/*
            if (compositionRepository.exists(
                    UUID.fromString(objectVersionId.getObjectId().getValue()))) {
                throw new HMSBadParams("Provided Id %s already exists".formatted(uid));
            }*/
            return (ObjectVersionId) uid;
        } else {
            throw new HMSBadParams("Provided Id %s is not a ObjectVersionId".formatted(uid));
        }
    }
/*
    /**
     * Public serializer entry point which will be called with composition dto fetched from database
     * and the desired target serialized string format. Will parse the composition dto into target
     * format either with a custom lambda expression for desired target format
     *
     * @param composition Composition dto from database
     * @param format      Target format
     * @return Structured string with string of data and content format
     */
  /*  public StructuredString serialize(CompositionDto composition, CompositionFormat format) {
        final StructuredString compositionString;
        switch (format) {
            case XML:
                compositionString = new StructuredString(
                        new CanonicalXML().marshal(composition.getComposition(), false), StructuredStringFormat.XML);
                break;
            case JSON:
                compositionString = new StructuredString(
                        new CanonicalJson().marshal(composition.getComposition()), StructuredStringFormat.JSON);
                break;
            case FLAT:
                compositionString = new StructuredString(
                        new FlatJasonProvider(createTemplateProvider())
                                .buildFlatJson(FlatFormat.SIM_SDT, composition.getTemplateId())
                                .marshal(composition.getComposition()),
                        StructuredStringFormat.JSON);
                break;
            case STRUCTURED:
                compositionString = new StructuredString(
                        new FlatJasonProvider(createTemplateProvider())
                                .buildFlatJson(FlatFormat.STRUCTURED, composition.getTemplateId())
                                .marshal(composition.getComposition()),
                        StructuredStringFormat.JSON);
                break;
            default:
                throw new UnexpectedSwitchCaseException(format);
        }
        return compositionString;
    }*/

    public Composition buildComposition(String content, CompositionFormat format, String templateId) {
        final Composition composition;
        switch (format) {
            case XML:
                composition = new CanonicalXML().unmarshal(content, Composition.class);
                break;
            case JSON:
                composition = new CanonicalJson().unmarshal(content, Composition.class);
                break;
            case FLAT:
                composition = new FlatJasonProvider(createTemplateProvider())
                        .buildFlatJson(FlatFormat.SIM_SDT, templateId)
                        .unmarshal(content);
                break;
            case STRUCTURED:
                composition = new FlatJasonProvider(createTemplateProvider())
                        .buildFlatJson(FlatFormat.STRUCTURED, templateId)
                        .unmarshal(content);
                break;
            default:
                throw new InternalServerException("unexpectd swicth" + format.toString());
        }
        return composition;
    }

    //    private

    private TemplateProvider createTemplateProvider() {
        return new TemplateProvider() {
            @Override
            public Optional<OPERATIONALTEMPLATE> find(String s) {
                return knowledgeCacheService.retrieveOperationalTemplate(s);
            }

            @Override
            public Optional<WebTemplate> buildIntrospect(String templateId) {
                if (templateId == null) {
                    return Optional.empty();
                }
                return Optional.ofNullable(knowledgeCacheService.getWebTemplate(templateId));
            }
        };
    }

    public static UUID extractUid(UIDBasedId uid) {
        return UUID.fromString(uid.getRoot().getValue());
    }

    public static ObjectVersionId buildObjectVersionId(
            UUID versionedObjectId, int sysVersion, SystemService systemService) {
        return new ObjectVersionId(
                versionedObjectId.toString(), systemService.getSystemId(), Integer.toString(sysVersion));
    }


}
