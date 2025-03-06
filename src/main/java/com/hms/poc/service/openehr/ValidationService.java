package com.hms.poc.service.openehr;

import com.hms.poc.utilities.Exceptions.HMSBadParams;
import com.hms.poc.utilities.Exceptions.InternalServerException;
import com.hms.poc.utilities.openehr.ValidationProperties;
import com.nedap.archie.query.RMPathQuery;
import com.nedap.archie.rm.composition.Composition;
import com.nedap.archie.rmobjectvalidator.APathQueryCache;
import com.nedap.archie.rmobjectvalidator.RMObjectValidator;
import org.ehrbase.openehr.sdk.terminology.openehr.TerminologyService;
import org.ehrbase.openehr.sdk.validation.CompositionValidator;
import org.ehrbase.openehr.sdk.validation.ConstraintViolation;
import org.ehrbase.openehr.sdk.validation.ConstraintViolationException;
import org.ehrbase.openehr.sdk.validation.terminology.ExternalTerminologyValidation;
import org.ehrbase.openehr.sdk.validation.terminology.ItemStructureVisitor;
import org.ehrbase.openehr.sdk.validation.webtemplate.FastRMObjectValidator;
import org.ehrbase.openehr.sdk.webtemplate.model.WebTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;

/**
 * {@link ValidationService} implementation.
 */
@Service
public class ValidationService{

    private final Logger logger = LoggerFactory.getLogger(this.getClass());

    private static final Pattern NAMESPACE_PATTERN = Pattern.compile("[a-zA-Z][a-zA-Z0-9-_:/&+?]*");

    private final KnowledgeCacheService knowledgeCacheService;

    private final TerminologyService terminologyService;

    private final ThreadLocal<CompositionValidator> compositionValidator;

    private final Map<String, RMPathQuery> rmPathQueryCache = new ConcurrentHashMap<>();

    public ValidationService(
            KnowledgeCacheService knowledgeCacheService,
            TerminologyService terminologyService,
            ValidationProperties validationProperties,
            ObjectProvider<ExternalTerminologyValidation> objectProvider,
            @Value("${cache.validation.useSharedRMPathQueryCache:true}") boolean sharedAqlQueryCache) {
        this.knowledgeCacheService = knowledgeCacheService;
        this.terminologyService = terminologyService;

        boolean disableStrictValidation = !validationProperties.validateRmConstraints();
        if (disableStrictValidation) {
            logger.warn("Disabling strict invariant validation. Caution is advised.");
        }

        APathQueryCache delegator;
        if (sharedAqlQueryCache) {
            delegator = new APathQueryCache() {
                @Override
                public RMPathQuery getApathQuery(String query) {
                    return rmPathQueryCache.computeIfAbsent(query, RMPathQuery::new);
                }
            };
        } else {
            logger.warn("shared RMPathQueryCache is disabled");
            delegator = null;
        }
        compositionValidator = ThreadLocal.withInitial(() -> createCompositionValidator(
                objectProvider, disableStrictValidation, delegator, validationProperties.checkForExtraNodes()));
    }

    private static CompositionValidator createCompositionValidator(
            ObjectProvider<ExternalTerminologyValidation> objectProvider,
            boolean disableStrictValidation,
            APathQueryCache delegator,
            boolean checkForChildrenNotInTemplate) {
        CompositionValidator validator =
                new CompositionValidator(null, checkForChildrenNotInTemplate, !disableStrictValidation, null);
        objectProvider.ifAvailable(validator::setExternalTerminologyValidation);

        setSharedAPathQueryCache(validator, delegator);
        return validator;
    }

    private static void setSharedAPathQueryCache(CompositionValidator validator, APathQueryCache delegator) {
        if (delegator == null) {
            return;
        }
        RMObjectValidator rmObjectValidator = validator.getRmObjectValidator();
        if (rmObjectValidator instanceof FastRMObjectValidator val) {
            val.setQueryCache(delegator);
        } else {
            try {
                // as RMObjectValidator.queryCache is hard-coded, it is replaced via reflection
                Field queryCacheField = RMObjectValidator.class.getDeclaredField("queryCache");
                queryCacheField.setAccessible(true);
                queryCacheField.set(rmObjectValidator, delegator);
            } catch (IllegalAccessException | NoSuchFieldException e) {
                throw new InternalServerException("Failed to inject shared RMPathQuery cache" +  e.toString());
            }
        }
    }


    public void check(Composition composition) {

        // check if this composition is valid for processing
        compositionMandatoryProperty(composition.getName(), "name");
        compositionMandatoryProperty(composition.getArchetypeNodeId(), "archetype_node_id");
        compositionMandatoryProperty(composition.getLanguage(), "language");
        compositionMandatoryProperty(composition.getCategory(), "category");
        compositionMandatoryProperty(composition.getComposer(), "composer");
        compositionMandatoryProperty(composition.getArchetypeDetails(), "archetype details");
        compositionMandatoryProperty(
                composition.getArchetypeDetails().getTemplateId(), "archetype details/template_id");

        String templateID = composition.getArchetypeDetails().getTemplateId().getValue();
        check(templateID, composition);

        logger.debug("Validated Composition against WebTemplate[{}]", templateID);
    }

    private void check(String templateID, Composition composition) {
        WebTemplate webTemplate;
        try {
            webTemplate = knowledgeCacheService.getWebTemplate(templateID);
        } catch (IllegalArgumentException e) {
            throw new InternalServerException(e.getMessage());
        }

        // Validate the composition based on WebTemplate
        List<ConstraintViolation> violations = compositionValidator.get().validate(composition, webTemplate);
        if (!violations.isEmpty()) {
            throw new ConstraintViolationException(violations);
        }

        // check code phrases against terminologies
        try {
            ItemStructureVisitor itemStructureVisitor = new ItemStructureVisitor(terminologyService);
            itemStructureVisitor.validate(composition);
        } catch (ReflectiveOperationException e) {
            throw new InternalServerException(e.toString());
        }
    }

    private void compositionMandatoryProperty(Object value, String attribute) {
        if (value == null) {
            logger.error("Composition missing mandatory attribute: %s".formatted(attribute));
            throw new HMSBadParams("Composition missing mandatory attribute: %s".formatted(attribute));
        }
    }
}

