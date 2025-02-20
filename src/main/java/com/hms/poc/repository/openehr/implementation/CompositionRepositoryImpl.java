package com.hms.poc.repository.openehr.implementation;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.hms.poc.repository.openehr.CompositionRepository;
import com.hms.poc.service.openehr.KnowledgeCacheService;
import com.hms.poc.utilities.TimeProvider;
import com.nedap.archie.rm.composition.Composition;
import org.jooq.DSLContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

@Repository
public class CompositionRepositoryImpl implements CompositionRepository {
    private final KnowledgeCacheService knowledgeCache;
    protected final DSLContext context;
    protected final TimeProvider timeProvider;
    private final Logger logger = LoggerFactory.getLogger(CompositionRepositoryImpl.class);

    public CompositionRepositoryImpl(
            DSLContext context,
            KnowledgeCacheService knowledgeCache,
            TimeProvider timeProvider) {
        this.context = context;
        this.timeProvider = timeProvider;
        this.knowledgeCache = knowledgeCache;
    }

    @Transactional
    public void commit(Long ehrId, Composition composition) {
        logger.info("Inside Compositionrepo");
        logger.info(composition.toString());
        try {
            logger.info(new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(composition));
        } catch (JsonProcessingException e) {
            logger.info("Exception while trying to print composition object");
        }
    }
}
