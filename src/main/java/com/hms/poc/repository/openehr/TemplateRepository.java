package com.hms.poc.repository.openehr;

import com.hms.poc.model.entity.TemplateStore;
import org.springframework.data.repository.ListCrudRepository;

public interface TemplateRepository extends ListCrudRepository<TemplateStore, Long>, CustomTemplateRepo {
}
