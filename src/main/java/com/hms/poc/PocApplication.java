package com.hms.poc;

import com.hms.poc.model.entity.Patient;
import com.hms.poc.repository.PatientDBRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.web.servlet.config.annotation.EnableWebMvc;

@SpringBootApplication
@EnableWebMvc
public class PocApplication {

	public static void main(String[] args) {

		ApplicationContext context = SpringApplication.run(PocApplication.class, args);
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
			System.out.println("Conditional CommandLineRunner running!- db initi");
			/*patientDBRepository.save(
					new Patient(null,"Patient 1", "10/10/1990", "Male", "abc1-xyc2-2323-2323", null, null)
			); */
		};
	}

}
