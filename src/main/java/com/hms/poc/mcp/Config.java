package com.hms.poc.mcp;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Config {


    @Bean
    ChatClient chatClient(ChatModel chatModel) {//, SyncMcpToolCallbackProvider toolCallbackProvider) {
        return ChatClient
                .builder(chatModel)
                //.defaultTools(toolCallbackProvider.getToolCallbacks())
                .build();
    }
}
