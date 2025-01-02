package integrationTests;

import com.hms.poc.PocApplication;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@Tag("integration")
@ActiveProfiles("test")
@SpringBootTest(
        classes = PocApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class PatientManagementIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private final Logger logger = LoggerFactory.getLogger(PatientManagementIntegrationTest.class);

    private String baseUrl;
    private List<String> patientIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        // Set the base URL before each test
        baseUrl = "http://localhost:" + port + "/api/patients";
        System.out.println(baseUrl);
    }

    @AfterEach
    void tearDown() {
        // Any cleanup after tests (e.g., delete patient if still present)
        // We can call this in each test or leave it empty for now

        // TO DO: delete patients in patientIds.
        System.out.println(patientIds);
    }

    // Adds a patient, tests and returns patient Id upon successful.
    String addPatient() {
        // 1. Add a patient using JSON
        String addPatientJson = """
                    {
                        "name": "Test patient 1",
                        "dob": "10/12/2012",
                        "gender": "Male",
                        "aadharId": "1234-1235-4353-2324"
                    }
                """;
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(addPatientJson, headers);

        logger.info(request.toString());
        System.out.println(request.toString());
        ResponseEntity<String> addResponse = restTemplate.postForEntity(baseUrl, request, String.class);
        assertThat(addResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);

        // Extract ID from response (assuming the response has the ID)
        String responseBody = addResponse.getBody();
        return extractPatientId(responseBody);
    }


    @Test
    void testAddPatient() {
        //String url = getBaseUrl();
        patientIds.add(addPatient());
    }

    private String extractPatientId(String responseBody) {
        // Logic to extract ID from the response JSON
        // Assuming the response contains a field "id"
        int idStartIndex = responseBody.indexOf("\"id\":") + 5;
        int idEndIndex = responseBody.indexOf(",", idStartIndex);
        return responseBody.substring(idStartIndex, idEndIndex).trim();
    }
}
