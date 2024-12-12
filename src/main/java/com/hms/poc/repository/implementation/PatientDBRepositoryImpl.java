package com.hms.poc.repository.implementation;

import com.hms.poc.repository.PatientDBRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PatientDBRepositoryImpl extends HMSRepositoryImpl implements PatientDBRepository {

    private final JdbcTemplate jdbcTemplate;

    @Autowired
    public PatientDBRepositoryImpl(JdbcTemplate jdbcTemplate) {
        super(jdbcTemplate);
        this.jdbcTemplate = jdbcTemplate;
    }
}