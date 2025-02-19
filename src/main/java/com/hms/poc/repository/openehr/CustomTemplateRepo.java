package com.hms.poc.repository.openehr;

import com.hms.poc.model.entity.TemplateStore;

import java.util.Optional;

public interface CustomTemplateRepo {
    Optional<TemplateStore> findByTemplateId(String templateId);
}
