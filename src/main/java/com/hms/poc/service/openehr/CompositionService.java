package com.hms.poc.service.openehr;

import com.hms.poc.model.dto.CompositionDto;
import com.hms.poc.repository.openehr.CompositionRepository;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import com.nedap.archie.rm.composition.Composition;
import com.nedap.archie.rm.support.identification.HierObjectId;
import com.nedap.archie.rm.support.identification.UIDBasedId;
import org.ehrbase.openehr.sdk.serialisation.flatencoding.FlatFormat;
import org.ehrbase.openehr.sdk.serialisation.flatencoding.FlatJasonProvider;
import org.ehrbase.openehr.sdk.webtemplate.model.WebTemplate;
import org.ehrbase.openehr.sdk.webtemplate.templateprovider.TemplateProvider;
import org.openehr.schemas.v1.OPERATIONALTEMPLATE;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class CompositionService {

    private final Logger logger = LoggerFactory.getLogger(CompositionService.class);

    private final ValidationService validationService;
    private final KnowledgeCacheService knowledgeCacheService;
    private final CompositionRepository compositionRepository;

    public CompositionService(
            KnowledgeCacheService knowledgeCacheService,
            ValidationService validationService,
            CompositionRepository compositionRepository){

        this.validationService = validationService;
        this.knowledgeCacheService = knowledgeCacheService;
        this.compositionRepository = compositionRepository;
    }


    public Optional<Long> create(Long ehrId, Composition objData, String templateId) {
        Long compositionId = createInternal(ehrId, objData);
        return Optional.of(compositionId);
    }

    /**
     * Creation of a new composition. With optional custom contribution, or one will be created.
     *
     * @param ehrId          ID of EHR
     * @param composition    RMObject instance of the given Composition to be created
     * @return ID of created composition
     * @throws InternalServerException when creation failed
     */
    private Long createInternal(Long ehrId, Composition composition) {

        // pre-step: validate
        validationService.check(composition);
        // commit via virtual thread.
        Optional<Long> compId = compositionRepository.commit(ehrId, composition);

        if (compId.isPresent()) {
            logger.debug("Composition created: id={}", compId.get());
            return compId.get();
        }

        throw new InternalServerException("Error creating composition");
    }

    public CompositionDto read(Long compositionId) {
        String compositionJson = compositionRepository.read(compositionId);
        String templateId = compositionRepository.getTemplateId(compositionId);
        Composition comp = buildComposition(compositionJson, templateId);
        comp.setUid(getUID(compositionId));
        return new CompositionDto(templateId,comp);
    }

    public Composition buildComposition(String content, String templateId) {
        return new FlatJasonProvider(createTemplateProvider())
                        .buildFlatJson(FlatFormat.SIM_SDT, templateId)
                        .unmarshal(content);
    }

    public String serialise(CompositionDto compositionDto, String templateId) {
        return new FlatJasonProvider(createTemplateProvider())
                        .buildFlatJson(FlatFormat.SIM_SDT, compositionDto.templateId())
                        .marshal(compositionDto.composition());
    }
    //    private
    private TemplateProvider createTemplateProvider() {
        return new TemplateProvider() {
            @Override
            public Optional<OPERATIONALTEMPLATE> find(String s) {
                return Optional.ofNullable(knowledgeCacheService.retrieveOperationalTemplate(s));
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

    private UIDBasedId getUID(Long value) {
        String uidString = "uuid:" + value;
        HierObjectId hierObjectId = new HierObjectId(uidString);
        return hierObjectId;
    }
}
