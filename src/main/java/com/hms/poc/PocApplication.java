package com.hms.poc;

import com.hms.poc.model.entity.Patient;
import com.hms.poc.repository.PatientDBRepository;
import com.hms.poc.service.openehr.TemplateService;
import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.ConfigurationPropertiesScan;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
@OpenAPIDefinition(
		info = @Info(
				title = "Patient Management API",
				description = "This is the API documentation for the Patient Management System.",
				version = "v1.0"
		))
@SpringBootApplication
@ConfigurationPropertiesScan
@EnableCaching
public class PocApplication {
	Logger logger = LoggerFactory.getLogger(PocApplication.class);

	public static void main(String[] args) {
		SpringApplication.run(PocApplication.class, args);
	}

	/**
	 * Initialises DB values during application startup.
	 * To be used with spring boot embedded db during development.
	 * @param patientDBRepository - patient repository
	 * @return CommandLineRunner
	 */
	@Bean
	@ConditionalOnProperty(name = "app.init.db", havingValue = "true")
	public CommandLineRunner init_db(PatientDBRepository patientDBRepository) {
		return args -> {
			logger.debug("Conditional CommandLineRunner running!- db initi");
			DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
			Date dob = Date.valueOf(LocalDate.parse("1990/10/14", formatter));
			patientDBRepository.save(
					new Patient(null,"Patient 1", dob, "Male", "", "Chennai", "123234567898", null, "1234567891", null, "Emergency Contact", "Father", "9087654321", null, "TEST_CREATOR_SAMPLE", null,"TEST_CREATOR_SAMPLE", null,null, null)
			);
			logger.debug("inserted test data successfully");
		};
	}

	@Bean
	public CommandLineRunner prePopulate(TemplateService templateService) {
		//Prepopulate the active archetypes
		return args -> {
			logger.debug("Pre-populating constant data");
			templateService.populateCaches();
			logger.debug("after pre populate");
			logger.debug(templateService.getArchetypes().toString());
		};
	}
}
