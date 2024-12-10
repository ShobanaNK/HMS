package com.hms.poc.repository;

import com.hms.poc.repository.implementation.PatientDBRepositoryImpl;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.jdbc.core.JdbcTemplate;

@Configuration
public class RepositoryConfig {

  /*  @Bean
    public PatientDBRepository patientDBRepository(JdbcTemplate jdbcTemplate) {
        return new PatientDBRepositoryImpl(jdbcTemplate); // Assuming you have an implementation
    } */
}
