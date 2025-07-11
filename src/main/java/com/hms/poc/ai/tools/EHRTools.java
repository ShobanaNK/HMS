package com.hms.poc.ai.tools;

import com.hms.poc.model.entity.EHRObservation;
import com.hms.poc.service.openehr.EHRService;
import com.hms.poc.service.openehr.TemplateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Service;

import java.util.Map;


@Service
public class EHRTools{

    private static final Logger logger = LoggerFactory.getLogger(EHRTools.class);
    private final EHRService ehrService;
    private final TemplateService templateService;
    //private final ChatMemory chatMemory;


    public EHRTools(EHRService ehrService, TemplateService templateService, ChatMemory chatMemory) {
        this.ehrService = ehrService;
        this.templateService = templateService;
        //this.chatMemory = chatMemory;
    }

    //@Tool(description = "Get all archetypes available in the system as a key value pair with key denoting the health record and value the archetype id corresponding to the health record.")
    // To be used more like a resource in MCP to build the system prompt.
    // DEPRECATED
    public Map getArchetypes() {
        logger.info("Checking for archetypes in toolCall...");

        //logger.info(toolContext.getToolCallHistory().toString());
        //AssistantMessage msg = (AssistantMessage) toolContext.getToolCallHistory().getLast();

        Map archetypes;
        try {
            archetypes = getArchetypeResource();
           /* ObjectMapper mapper = new ObjectMapper();
            String jsonArchetypes = mapper.writeValueAsString(archetypes);
            //Manually append it as a FunctionMessage
            String conversationId = "ehr-" + toolContext.getContext().get("userId") +
                                    '-' + toolContext.getContext().get("patientId");
            logger.info("Persisting tool call....");
            logger.info(msg.getMetadata().toString());
            AIUtils.persistToolResult(chatMemory, conversationId, (String) msg.getToolCalls().get(0).id(), "getArchetypes", jsonArchetypes, msg);*/
        } catch (Exception e) {
            logger.error(e.toString());
            throw new RuntimeException(e.getMessage());
        }
        return archetypes;
    }

    public Map getArchetypeResource() {
        logger.info("getting available archetypes");
        return templateService.getArchetypes();
    }

    @Tool(description = "Given the patient id and the archetype id, returns a Map of observation values for the archetype for the patient. The key is the date of the observation in MM/dd/yyyy format and the value is the observation value.")
    public EHRObservation getObservationValues(ToolContext toolContext,
                                               @ToolParam(description = "archetypeId. Id of the requested health record.") Long archetypeId) {
        logger.info(String.format("getting observations for patient %d and archetype %d", (Long) toolContext.getContext().get("patientId"), archetypeId));
        return ehrService.getObservation(archetypeId,
                (Long) toolContext.getContext().get("patientId"),
                (Long) toolContext.getContext().get("ehrId"));
    }
}
