package com.hms.poc.ai;

import com.hms.poc.ai.tools.EHRTools;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.MessageChatMemoryAdvisor;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.memory.MessageWindowChatMemory;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class AIConfig {

    //@Autowired
    //ChatMemory ehrChatMemory;
    @Bean
    public ChatMemory ehrChatMemory() {
        return MessageWindowChatMemory.builder().build();
    }

    @Bean
    ChatClient ehrChatClient(ChatModel chatModel, EHRTools ehrTools, ChatMemory chatMemory) {//, SyncMcpToolCallbackProvider toolCallbackProvider) {
        return ChatClient
                .builder(chatModel)
                .defaultAdvisors(MessageChatMemoryAdvisor.builder(chatMemory).build())
                .defaultTools(ehrTools)
                .build();
    }

    @Bean
    ChatClient genericChatClient(ChatModel chatModel, EHRTools ehrTools) {//, SyncMcpToolCallbackProvider toolCallbackProvider) {
        return ChatClient
                .builder(chatModel)
                .build();
    }
}
