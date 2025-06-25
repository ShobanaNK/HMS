package com.hms.poc.ai;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.Message;
import org.springframework.ai.chat.messages.ToolResponseMessage;

import java.util.List;

public class AIUtils {
    private static final Logger logger = LoggerFactory.getLogger(AIUtils.class);

    /** Patch the tool’s JSON result back into the chat memory */
    public static void persistToolResult(ChatMemory chatMemory,
                                         String conversationId,
                                         String toolCallId,
                                         String toolName,
                                         String jsonResult,
                                         Message msg) {
        ToolResponseMessage toolMsg = new ToolResponseMessage(
                List.of(new ToolResponseMessage.ToolResponse(toolCallId, toolName, jsonResult))
        );
        chatMemory.add(conversationId, msg);
        chatMemory.add(conversationId, toolMsg);
        logger.info(chatMemory.get(conversationId).toString());
    }

}
