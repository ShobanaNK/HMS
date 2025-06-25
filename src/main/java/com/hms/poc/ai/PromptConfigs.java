package com.hms.poc.ai;

import org.springframework.ai.chat.prompt.PromptTemplate;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.Resource;
import org.springframework.util.StreamUtils;

import java.io.IOException;
import java.nio.charset.StandardCharsets;

@Configuration
public class PromptConfigs {
    @Bean
    public PromptTemplate ehrSystemPromptTemplate(
            @Value("classpath:prompts/ehragent-system-prompt.txt") Resource promptResource) throws IOException {

        String promptText = StreamUtils.copyToString(
                promptResource.getInputStream(), StandardCharsets.UTF_8);

        return new PromptTemplate(promptText);
    }
}
