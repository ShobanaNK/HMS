package com.hms.poc.utilities.openehr;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.hms.poc.model.TemplateElement;
import com.hms.poc.model.TemplateInput;
import com.hms.poc.model.dto.TemplateDto;
import com.hms.poc.service.common.FileStorageService;
import com.hms.poc.service.openehr.KnowledgeCacheService;
import org.ehrbase.openehr.sdk.webtemplate.model.WebTemplate;
import org.ehrbase.openehr.sdk.webtemplate.model.WebTemplateInput;
import org.ehrbase.openehr.sdk.webtemplate.model.WebTemplateNode;
import org.ehrbase.openehr.sdk.webtemplate.model.WebTemplateValidation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

@Service
public class OptParser {
    private final KnowledgeCacheService knowledgeCacheService;
    private final FileStorageService fileStorageService;
    private final Logger logger = LoggerFactory.getLogger(OptParser.class);

    static List<String> skipInPath = Arrays.asList("HISTORY", "ITEM_TREE");

    public OptParser(FileStorageService fileStorageService, KnowledgeCacheService knowledgeCacheService) {
        this.fileStorageService = fileStorageService;
        this.knowledgeCacheService = knowledgeCacheService;
    }

    public TemplateDto parse(String templateId) {
        String parsedJson = null;
        try {

            WebTemplate webTemplate = knowledgeCacheService.getWebTemplate(templateId);
            WebTemplateNode rootNode = webTemplate.getTree();

            TemplateDto templateDto = new TemplateDto(templateId, new ArrayList<TemplateElement>());
            parseRecursively(rootNode, "", "", templateDto);

            ObjectMapper objectMapper = new ObjectMapper();
            parsedJson = objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(templateDto);
            System.out.println(parsedJson);

            return templateDto;
        } catch(Exception e){
            logger.info("failed parsing the uploaded template.");
            logger.info(e.toString());
        }


        return null;
    }

    private void parseRecursively(WebTemplateNode node, String parentPath, String parentNodeId, TemplateDto templateDto) throws JsonProcessingException {
        String path = parentPath;

        // Do not store the in context elements as they will be handled separately and may not need input from form.
        Boolean inContext = node.getInContext();
        if (inContext!=null && inContext) return;

        // Skip the elements whose id does not come in the flat json key.
        if (!skipInPath.contains(node.getRmType())) {
            String minMaxString = String.format("[%d..%d]",node.getMin(), node.getMax());
            path = path + "/" + node.getId() + minMaxString;
        }

        if (node.getRmType().equals("OBSERVATION") || node.getRmType().equals("INSTRUCTION")) {
            parentNodeId = node.getNodeId();
        }

        if (node.getRmType().equals("ELEMENT")) {

            TemplateElement element;
            WebTemplateNode valueElement = node.getChildren().stream().filter(n -> n.getId().equals("value")).findFirst().orElse(null);
            //parse only the value element which is required.
            if (valueElement != null) {
                if(!valueElement.getInputs().isEmpty()) {
                    //String minMaxString = String.format("[%d..%d]",valueElement.getMin(), valueElement.getMax());
                    String archetypeId = valueElement.getNodeId();
                    element = new TemplateElement(path,
                            //valueElement.getInContext(),
                            //valueElement.getRmType(),
                            valueElement.getName(),
                            parentNodeId + "/" + archetypeId,
                            //valueElement.getMin(),
                            //valueElement.getMax(),
                            new ArrayList<TemplateInput>()
                    );


                    for (WebTemplateInput input : valueElement.getInputs()) {
                        WebTemplateValidation webTemplateValidation = input.getValidation();
                        element.addInput(new TemplateInput(input.getSuffix(),
                                input.getType(),
                                input.getDefaultValue(),
                                input.getValidation(),
                                input.getList()));
                    }

                    templateDto.addElement(element);
                }
            }
        }


        List<WebTemplateNode> children = node.getChildren();
        for (WebTemplateNode childNode : children) {
            parseRecursively(childNode, path, parentNodeId, templateDto);
        }
    }
}


