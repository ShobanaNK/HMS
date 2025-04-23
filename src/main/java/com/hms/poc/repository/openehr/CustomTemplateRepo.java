package com.hms.poc.repository.openehr;

import com.hms.poc.model.dto.TemplateDto;
import com.hms.poc.model.entity.TemplateStore;

import java.util.HashMap;
import java.util.Optional;

public interface CustomTemplateRepo {
    Optional<TemplateStore> findByTemplateId(String templateId);
    Boolean saveTemplateElements(TemplateDto templateDto);
    HashMap<String, Long> getAppArchetypes();
    HashMap<String, Long> fetchArchetypes();
}
