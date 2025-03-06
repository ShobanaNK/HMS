package com.hms.poc.repository;

import com.hms.poc.model.InsuranceCompany;
import org.springframework.data.repository.ListCrudRepository;
import org.springframework.stereotype.Repository;

public interface InsuranceCompanyDBRepository extends ListCrudRepository<InsuranceCompany, Long> {
}
