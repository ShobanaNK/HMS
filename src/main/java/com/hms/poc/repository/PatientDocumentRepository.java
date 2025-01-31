package com.hms.poc.repository;

import com.hms.poc.model.entity.PatientDocument;
import org.springframework.data.repository.CrudRepository;

public interface PatientDocumentRepository extends CrudRepository<PatientDocument, Long> {
}
