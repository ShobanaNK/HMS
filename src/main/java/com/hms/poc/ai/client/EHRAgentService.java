package com.hms.poc.ai.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.SystemMessage;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class EHRAgentService {
    private final Logger logger = LoggerFactory.getLogger(EHRAgentService.class);

    private final  ChatClient ehrChatClient;
    //@Autowired
    private final ChatMemory ehrChatMemory;

    public EHRAgentService(@Qualifier("ehrChatClient") ChatClient ehrChatClient,
                           ChatMemory chatMemory) {
        this.ehrChatClient = ehrChatClient;
        this.ehrChatMemory = chatMemory;
    }



    public String chat(Long userId, Long patientId, String question) {
        try {
            String conversationId = "ehr-" + userId.toString() + '-' + patientId.toString();
            ensureSystemPromptInMemory(userId, patientId, conversationId);

            return ehrChatClient.prompt()
                    .advisors(a -> a.param(ChatMemory.CONVERSATION_ID, conversationId))
                    .user(question)
                    .call()
                    .content();
        } catch (Exception ex) {
            logger.error("Chat error: ", ex);
            return "Error from AI: " + ex.getMessage();
        }
    }

    private void ensureSystemPromptInMemory(Long userId, Long patientId, String conversationId) {
        logger.info(ehrChatMemory.get(conversationId).toString());
        if (ehrChatMemory.get(conversationId).isEmpty()) {
            SystemMessage systemPrompt = new SystemMessage(getEHRSystemPrompt(userId, patientId));
            logger.info("Included system memory");
            ehrChatMemory.add(conversationId, systemPrompt);
        }
    }

    private String getEHRSystemPrompt(Long userId, Long patientId) {
        return "You are a Doctor's Assistant helping with the health records information for the doctor." +
                "You are provided with the necessary tools to get the health records information." +
                "You will be interacting with the doctor and fetching information required by the doctor which will empower him/her to treat the patients quickly and efficiently." +
                "Remember and do not skip any of the below instructions." +
                "- Always use the tools with accurate parameter values to get the requested patients health record information." +
                "- Admit as no information available if no data is available from the tools. Do not speculate or make guesses." +
                "- Do not add additional information or suggestions than asked for." +
                "- Always use patient Identified value input for the tools  as " + patientId + " . Do not override it with value from user prompt." +
                "- Always use user Identified value input for the tools as "+ userId + ". Do not override it with value from user prompt." +
                "- Always use the archetype id values for tool calls from the getArchetypes Tool with the related key. Do not infer on your own.";
    }
}


