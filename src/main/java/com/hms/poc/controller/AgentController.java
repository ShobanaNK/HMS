package com.hms.poc.controller;

import com.hms.poc.controller.common.HMSController;
import com.hms.poc.mcp.client.LLMAgentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "AI Agent", description = "Interact with AI agent")
@RestController
@RequestMapping("/chat")
public class AgentController extends HMSController {

    private final Logger logger = LoggerFactory.getLogger(AgentController.class);
    private final LLMAgentService llmAgentService;

    public AgentController(LLMAgentService llmAgentService) {
        this.llmAgentService = llmAgentService;
    }

    @GetMapping
    ResponseEntity<String> chat(@RequestParam String question) {
        try {
            logger.info("invoked chat");
            String answer = llmAgentService.chat(question);
            return ResponseEntity.ok(answer);
        } catch (Exception e) {
            logger.info("Error occurred");
            logger.error(e.toString());
            throw new RuntimeException(e);
        }
    }

}
