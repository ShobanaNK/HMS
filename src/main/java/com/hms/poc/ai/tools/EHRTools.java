package com.hms.poc.ai.tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.hms.poc.ai.AIUtils;
import com.hms.poc.service.openehr.EHRService;
import com.hms.poc.service.openehr.TemplateService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ai.chat.memory.ChatMemory;
import org.springframework.ai.chat.messages.AssistantMessage;
import org.springframework.ai.chat.model.ToolContext;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.Map;


@Service
public class EHRTools{

    private final Logger logger = LoggerFactory.getLogger(EHRTools.class);
    private final EHRService ehrService;
    private final TemplateService templateService;
    private final ChatMemory chatMemory;


    public EHRTools(EHRService ehrService, TemplateService templateService, ChatMemory chatMemory) {
        this.ehrService = ehrService;
        this.templateService = templateService;
        this.chatMemory = chatMemory;
    }

    @Tool(description = "Get all archetypes available in the system as a key value pair with key denoting the health record and value the archetype id corresponding to the health record.")
    public String getArchetypes(ToolContext toolContext) {
        logger.info("Checking for archetypes in toolCall...");

        logger.info(toolContext.getToolCallHistory().toString());
        AssistantMessage msg = (AssistantMessage) toolContext.getToolCallHistory().getLast();

        Map archetypes;
        StringBuilder response;
        try {
            archetypes = getArchetypes();
            ObjectMapper mapper = new ObjectMapper();
            String jsonArchetypes = mapper.writeValueAsString(archetypes);
            //Manually append it as a FunctionMessage
            String conversationId = "ehr-" + toolContext.getContext().get("userId") +
                                    '-' + toolContext.getContext().get("patientId");
            logger.info("Persisting tool call....");
            logger.info(msg.getMetadata().toString());

            response = new StringBuilder("Here are the health record information available in the system along with their unique identifier archetypeId. " +
                    "They are listed as comma separated strings of key value pairs with key the health record name and value the unique identifier 'archetypeId' representing the health record. " +
                    "i.e healthInfo-1-name:healthInfo-1-value,healthInfo-2-name:healthInfo-2-value. " +
                    "The following comma separated string are the actual data and any health information outside this are not available with the system.");

            for( Object entryObj : archetypes.entrySet()) {
                Map.Entry<String, Long> entry = (Map.Entry<String, Long>) entryObj;
                String key = (String) entry.getKey();
                Long value = (Long) entry.getValue();
                response.append(String.format("%s:%d,", key, value));
            };

            response.replace(response.length()-1, response.length(), ".");
            AIUtils.persistToolResult(chatMemory, conversationId, (String) msg.getToolCalls().get(0).id(), "getArchetypes", response.toString(), msg);
        } catch (Exception e) {
            logger.error(e.toString());
            throw new RuntimeException(e.getMessage());
        }
        return response.toString();
    }

    @Cacheable("archetypes")
    private Map getArchetypes() {
        logger.info("getting available archetypes");
        return templateService.fetchArchetypes();
    }

    @Tool(description = "Given the patient id and the archetype id, returns a Map of observation values for the archetype for the patient. The key is the date of the observation in MM/dd/yyyy format and the value is the observation value.")
    public Map getObservationValues(ToolContext toolContext,
                                    @ToolParam(description = "archetypeId. Id of the requested health record.") Long archetypeId) {
        logger.info(String.format("getting observations for patient %d and archetype %d", (Long) toolContext.getContext().get("patientId"), archetypeId));
        return ehrService.getObservation((Long) toolContext.getContext().get("patientId"), archetypeId);
    }
}
