package com.hms.poc.mcp.client;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class LLMAgentService {
    private final Logger logger = LoggerFactory.getLogger(LLMAgentService.class);

    public final ChatClient chatClient;

    public LLMAgentService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    public String chat(String question) {
        if (question == null || question.isEmpty()) {
            logger.info("empry question");
            question = "what is 9+2?";
        }
        logger.info(question);
        try {
            return chatClient.prompt().user(question).call().content();
        } catch (Exception ex) {
            logger.error("Chat error: ", ex);
            return "Error from AI: " + ex.getMessage();
        }
    }
}
