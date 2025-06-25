package com.hms.poc.ai.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

@Service
public class EHRAgentService {
    private final Logger logger = LoggerFactory.getLogger(EHRAgentService.class);

    private final  ChatClient ehrChatClient;
    private final ChatMemory ehrChatMemory;
    private final PromptTemplate systemPromptTemplate;

    public EHRAgentService(@Qualifier("ehrChatClient") ChatClient ehrChatClient,
                           @Qualifier("ehrSystemPromptTemplate") PromptTemplate systemPromptTemplate,
                           ChatMemory chatMemory) {
        this.ehrChatClient = ehrChatClient;
        this.ehrChatMemory = chatMemory;
        this.systemPromptTemplate = systemPromptTemplate;
    }



    public String chat(Long userId, Long patientId, String question) {
        try {
            String conversationId = "ehr-" + userId.toString() + '-' + patientId.toString();
            ensureSystemPromptInMemory(conversationId);

            Map<String, Object> toolContext = new HashMap();
            toolContext.put("userId", userId);
            toolContext.put("patientId", patientId);

            return ehrChatClient.prompt()
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                    .user(question)
                    .toolContext(toolContext)
                    .call()
                    .content();
        } catch (Exception ex) {
            logger.error("Chat error: ", ex);
            return "Error from AI: " + ex.getMessage();
        }
    }

    private void ensureSystemPromptInMemory(String conversationId) {
        logger.info(ehrChatMemory.get(conversationId).toString());
        if (ehrChatMemory.get(conversationId).isEmpty()) {
            SystemMessage systemPrompt = new SystemMessage(getEHRSystemPrompt());
            logger.info("Included system memory");
            ehrChatMemory.add(conversationId, systemPrompt);
        }
    }

    private String getEHRSystemPrompt() {
        String systemPrompt = systemPromptTemplate.create().getContents();

        logger.info(systemPrompt);
        return systemPrompt;
    }
}


