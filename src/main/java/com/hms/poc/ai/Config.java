package com.hms.poc.ai;

import com.hms.poc.ai.tools.EHRTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class Config {


    @Bean
    ChatClient chatClient(ChatModel chatModel, EHRTools ehrTools) {//, SyncMcpToolCallbackProvider toolCallbackProvider) {
        return ChatClient
                .builder(chatModel)
                .defaultTools(ehrTools)
                .build();
    }
}
