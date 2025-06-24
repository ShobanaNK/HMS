package com.hms.poc.controller;

import com.hms.poc.ai.client.EHRAgentService;
import com.hms.poc.controller.common.HMSController;
import com.hms.poc.ai.client.LLMAgentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@Tag(name = "AI Agent", description = "Interact with AI agent")
@RestController
@RequestMapping("/chat")
public class AgentController extends HMSController {

    private final Logger logger = LoggerFactory.getLogger(AgentController.class);
    private final LLMAgentService llmAgentService;
    private final EHRAgentService ehrAgentService;

    public AgentController(LLMAgentService llmAgentService, EHRAgentService ehrAgentService) {
        this.llmAgentService = llmAgentService;
        this.ehrAgentService = ehrAgentService;
    }

    @GetMapping
    ResponseEntity<String> chat(@RequestParam String question,
                                @RequestParam(defaultValue = "false") Boolean ehrAgent) {
        try {
            logger.info("invoked chat");
            String answer;
            if (ehrAgent) {
                answer = llmAgentService.chat(question);
            } else {
                answer = llmAgentService.chat(question);
            }
            return ResponseEntity.ok(answer);
        } catch (Exception e) {
            logger.info("Error occurred");
            logger.error(e.toString());
            throw new RuntimeException(e);
        }
    }

    @GetMapping("/ehr")
    ResponseEntity<String> chatWithEHRAgent(@RequestParam String question,
                                @RequestParam Long patientId,
                                @RequestParam Long userId) {
        try {
            logger.info("invoked ehr chat");
            String answer = ehrAgentService.chat(userId, patientId, question);
            return ResponseEntity.ok(answer);
        } catch (Exception e) {
            logger.info("Error occurred");
            logger.error(e.toString());
            throw new RuntimeException(e);
        }
    }

}
