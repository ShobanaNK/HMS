package com.hms.poc.ai.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

@Service
public class LLMAgentService {
    private final Logger logger = LoggerFactory.getLogger(LLMAgentService.class);

    public final ChatClient genChatClient;

    public LLMAgentService(@Qualifier("genericChatClient") ChatClient genChatClient) {
        this.genChatClient = genChatClient;
    }

    public String chat(String question) {
        try {
            return genChatClient.prompt().user(question).call().content();
        } catch (Exception ex) {
            logger.error("Chat error: ", ex);
            return "Error from AI: " + ex.getMessage();
        }
    }
}
