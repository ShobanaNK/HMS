package com.hms.poc.repository.openehr.implementation;

import com.hms.poc.repository.openehr.CompositionRepository;
import com.hms.poc.service.openehr.KnowledgeCacheService;
import com.hms.poc.utilities.SystemService;
import com.hms.poc.utilities.TimeProvider;
import com.nedap.archie.rm.composition.Composition;
import jakarta.annotation.Nullable;
import org.jooq.DSLContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

public class CompositionRepositoryImpl implements CompositionRepository {
    private final KnowledgeCacheService knowledgeCache;
    protected final DSLContext context;
    //protected final ContributionRepository contributionRepository;

    protected final SystemService systemService;
    protected final TimeProvider timeProvider;
    private final Logger logger = LoggerFactory.getLogger(CompositionRepositoryImpl.class);

    public CompositionRepositoryImpl(
            DSLContext context,
            //ContributionRepository contributionRepository,
            SystemService systemService,
            KnowledgeCacheService knowledgeCache,
            TimeProvider timeProvider) {
        this.context = context;
        this.systemService = systemService;
        this.timeProvider = timeProvider;
        this.knowledgeCache = knowledgeCache;
    }

    @Transactional
    public void commit(UUID ehrId, Composition composition, @Nullable UUID contributionId, @Nullable UUID auditId) {
        logger.info("Inside Compositionrepo");
        logger.info(composition.toString());
    }

    /*public boolean isTemplateUsed(String templateId) {
        Optional<UUID> templateUuid = knowledgeCache.findUuidByTemplateId(templateId);
        if (templateUuid.isEmpty()) {
            return false;
        }

        return context.select(COMP_VERSION.VO_ID)
                .from(COMP_VERSION)
                .where(COMP_VERSION.TEMPLATE_ID.eq(templateUuid.get()), COMP_VERSION.SYS_VERSION.eq(1))
                .limit(1)
                .unionAll(context.select(COMP_VERSION_HISTORY.VO_ID)
                        .from(COMP_VERSION_HISTORY)
                        .where(
                                COMP_VERSION_HISTORY.TEMPLATE_ID.eq(templateUuid.get()),
                                COMP_VERSION_HISTORY.SYS_VERSION.eq(1))
                        .limit(1))
                .limit(1)
                .fetchOptional()
                .isPresent();
    }*/
}
