package com.hms.poc.service;

import com.hms.poc.model.InsuranceCompany;
import com.hms.poc.model.entity.Patient;
import com.hms.poc.repository.InsuranceCompanyDBRepository;
import com.hms.poc.utilities.Exceptions.HMSBadParams;
import com.hms.poc.utilities.Exceptions.HMSEntityNotFoundException;
import com.hms.poc.utilities.Exceptions.OperationNotPermitted;
import com.hms.poc.utilities.MessageConstants;
import org.jooq.impl.QOM;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class InsuranceCompanyService {
    private final InsuranceCompanyDBRepository insuranceCompanyDBRepository;
    private final Logger logger = LoggerFactory.getLogger(InsuranceCompanyService.class);

    public InsuranceCompanyService(InsuranceCompanyDBRepository insuranceDBRepository) {
        this.insuranceCompanyDBRepository = insuranceDBRepository;
    }

    /**
     * getInsuranceCompanies
     *  Returns all insurance company names.
     * @return List<InsuranceCompany>
     */
    public List<InsuranceCompany> getInsuranceCompanies() {
        return insuranceCompanyDBRepository.findAll();
    }

    /**
     * getInsuranceCompanyById
     *  given if retrieves theinsurance company details.
     * @param id
     * @return InsuranceCompany
     */
    public InsuranceCompany getInsuranceCompanyById(Long id) {
        Optional<InsuranceCompany> insCmp= insuranceCompanyDBRepository.findById(id);
        return insCmp.orElse(null);
    }

    /**
     * addInsuranceCompany
     *  Adds new insurance company into db.
     * @param insuranceCompany
     * @return updated InsuranceCompany
     */
    public InsuranceCompany addInsuranceCompany(InsuranceCompany insuranceCompany) {
        InsuranceCompany companyToAdd = new InsuranceCompany(insuranceCompany.name());
        return insuranceCompanyDBRepository.save(companyToAdd);
    }


    /**
     * updateInsuranceCompany
     *  updates the company details by given company id.
     * @param companyId
     * @param insuranceCompany
     * @return updated InsuranceCompany
     */
    public InsuranceCompany updateInsuranceCompany(Long companyId, InsuranceCompany insuranceCompany) {
        if (insuranceCompany.id() != null && !insuranceCompany.id().equals(companyId)) {
            throw new HMSBadParams(MessageConstants.INSCMP_ID_MISMATCH_REQUEST.getDescription());
        }

        Optional<InsuranceCompany> OptionalCompany = insuranceCompanyDBRepository.findById(companyId);
        if (OptionalCompany.isPresent()) {
            InsuranceCompany dbCompany = OptionalCompany.get();
            // Since insurance company only has name field for now, directly copying the name.
            // May need to update to Copy/Merge if not Empty logic as more fields are added.
            InsuranceCompany companyToUpdate = new InsuranceCompany(companyId, insuranceCompany.name());
            return insuranceCompanyDBRepository.save(companyToUpdate);
        } else {
            throw new HMSEntityNotFoundException(MessageConstants.INSCMP_NOT_EXISTS.getDescription());
        }
    }

    /**
     * deleteInsuranceCompany
     *  Hard deletes insurance company by given id.
     * @param companyId
     */
    public void deleteInsuranceCompany(Long companyId) {
         insuranceCompanyDBRepository.deleteById(companyId);
    }
}
