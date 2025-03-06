package com.hms.poc;

import com.hms.poc.model.entity.Patient;
import com.hms.poc.repository.PatientDBRepository;
import com.hms.poc.utilities.constants.MessageConstants;
import org.junit.jupiter.api.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.ActiveProfiles;

import java.sql.Date;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@ActiveProfiles("Test")
@SpringBootTest(
        classes = PocApplication.class,
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
class PatientManagementIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @Autowired
    private PatientDBRepository patientRepository;

    private final Logger logger = LoggerFactory.getLogger(PatientManagementIntegrationTest.class);

    private String baseUrl;
    private List<String> createdPatientIds = new ArrayList<>();

    @BeforeEach
    void setUp() {
        // Set the base URL before each test
        baseUrl = "http://localhost:" + port + "/patients";
    }

    @AfterEach
    void tearDown() {
        // Executed after each tests.
        // Clean Up: delete patients in createdPatientIds using repository.
        System.out.println(createdPatientIds);
        for (String patientId : createdPatientIds) {
            patientRepository.deleteById(Long.valueOf(patientId));
        }
        createdPatientIds.clear();
    }

    @Test
    void testAddPatient() {
        // Add a patient using JSON
        String addPatientJson = """
                    {
                        "name": "INT Test Patient 1",
                        "dob": "2012/12/10",
                        "gender": "Male",
                        "aadharId": "1234-1235-4353-2324",
                        "location": "Bangalore",
                        "phoneNumber": "1234567893",
                        "emergencyContactName": "Emergency",
                        "emergencyRelation": "Spouse",
                        "emergencyContactNumber": "2345678965"
                    }
                """;

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> request = new HttpEntity<>(addPatientJson, headers);

        // API call
        ResponseEntity<String> addResponse = restTemplate.postForEntity(baseUrl, request, String.class);
        // check for status code, patient id and name match.
        assertThat(addResponse.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        String responseBody = addResponse.getBody();
        assertThat(responseBody).contains("INT Test Patient 1");
        String patientId = extractPatientId(responseBody);
        assertThat(patientId).isNotEmpty();

        // Make sure the created patient is cleanedup
        createdPatientIds.add(patientId);
    }

    @Test
    void testGetPatientById() {
        // url to test
        String geturl = baseUrl + "/{id}";

        // Setup Patient to test via repository
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        Patient patient = new Patient(null, "INT Test Patient 2", Date.valueOf(LocalDate.parse("2020/12/12", formatter)), "Female", null, "Chennai", "8907-1234-6579-2345", null, "1234567899", null, "Emergency Contact", "Mother", "9987654321",null,"TEST_CREATOR_SAMPLE",null, "TEST_CREATOR_SAMPLE",null,null, null);
        Patient patientToTest = patientRepository.save(patient);
        // Make sure the created patient is cleanedup
        createdPatientIds.add(patientToTest.id().toString());

        // API call
        ResponseEntity<String> getResponse = restTemplate.getForEntity(geturl, String.class, patientToTest.id());

        // check status and content for name and id.
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        String responseBody = getResponse.getBody();
        assertThat(responseBody).contains("INT Test Patient 2");
        assertThat(extractPatientId(responseBody)).isEqualTo(patientToTest.id().toString());

    }

    @Test
    void testUpdatePatient() {

        // Setup Patient to test via repository
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        Patient patient = new Patient(null, "INT Test Patient 2", Date.valueOf(LocalDate.parse("2020/12/12", formatter)), "Female", null, "Chennai", "8907-1234-6579-2345", null, "1234567899", null, "Emergency Contact", "Mother", "9987654321",null,"TEST_CREATOR_SAMPLE",null, "TEST_CREATOR_SAMPLE",null,null, null);
        Patient patientToTest = patientRepository.save(patient);

        // Make sure the created patient is cleanedup
        createdPatientIds.add(patientToTest.id().toString());

        // Update patient
        String updatePatientJson = """
                    {
                        "name": "INT Test Patient 2",
                        "dob": "2022/12/10"
                    }
                """;

        ResponseEntity<String> updateResponse = updatePatient(patientToTest.id().toString(), updatePatientJson);

        // Assertions: Verify the update was successful
        assertThat(updateResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        String responseBody = updateResponse.getBody();
        assertThat(responseBody).contains("2022/12/10");
        assertThat(extractPatientId(responseBody)).isEqualTo(patientToTest.id().toString());

        // Test update failure when id in request doesn't match that in payload.
        updatePatientJson = """
                    {
                        "id": 10001,
                        "name": "INT Test Patient 2",
                        "gender": "Male"
                    }
                """;
        updateResponse = updatePatient(patientToTest.id().toString(), updatePatientJson);
        // Assertions: Verify the update was not performed
        assertThat(updateResponse.getStatusCode())
                .withFailMessage("Update should failure when id in request doesn't match that in payload.")
                .isEqualTo(HttpStatus.BAD_REQUEST);
        responseBody = updateResponse.getBody();
        assertThat(responseBody)
                .withFailMessage("Update should failure when id in request doesn't match that in payload.")
                .contains(MessageConstants.PATIENT_ID_MISMATCH_REQUEST.getDescription());

        // Verify: Soft deleted patients are not allowed to be updated.
        patientRepository.softDelete(patientToTest.id());

        updatePatientJson = """
                    {
                        "name": "INT Test Patient 2",
                        "gender": "Male"
                    }
                """;
        updateResponse = updatePatient(patientToTest.id().toString(), updatePatientJson);
        // Assertions: Verify the update was not performed
        assertThat(updateResponse.getStatusCode())
                .withFailMessage("Soft deleted patients should not be updated.")
                .isEqualTo(HttpStatus.OK);
        responseBody = updateResponse.getBody();
        assertThat(responseBody)
                .withFailMessage("Soft deleted patients should not be updated.")
                .contains(MessageConstants.PATIENT_ALREADY_DELETED_UPDATE.getDescription());
    }

    /**
     * Builds API call to update patient.
     * @param patientId
     * @param updatePatientJson
     * @return
     */
    ResponseEntity<String> updatePatient(String patientId, String updatePatientJson) {
        // update url
        String putUrl = baseUrl + "/{id}";

        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> updateRequest = new HttpEntity<>(updatePatientJson, headers);

        // API call
        return restTemplate.exchange(putUrl, HttpMethod.POST, updateRequest, String.class, patientId);
    }

    @Test
    void testDeletePatient() {
        // Setup Patient to test via repository
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        Patient patient = new Patient(null, "INT Test Patient 2", Date.valueOf(LocalDate.parse("2020/12/12", formatter)), "Female", null, "Chennai", "8907-1234-6579-2345", null, "1234567899", null, "Emergency Contact", "Mother", "9987654321",null,"TEST_CREATOR_SAMPLE",null, "TEST_CREATOR_SAMPLE",null,null, null);
        Patient patientToTest = patientRepository.save(patient);

        // Make sure the created patient is cleanedup
        createdPatientIds.add(patientToTest.id().toString());

        ResponseEntity<String> deleteResponse = deletePatient(patientToTest.id().toString());

        // verification
        assertThat(deleteResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        String responseBody = deleteResponse.getBody();
        assertThat(responseBody).contains(MessageConstants.PATIENT_DELETION_SUCCESSFUL.getDescription());

        // deleting a deleted patient should throw 208
        deleteResponse = deletePatient(patientToTest.id().toString());

        // verification
        assertThat(deleteResponse.getStatusCode())
                .withFailMessage("Deleting a deleted patient, should throw 208.")
                .isEqualTo(HttpStatus.ALREADY_REPORTED);
        responseBody = deleteResponse.getBody();
        assertThat(responseBody).contains(MessageConstants.PATIENT_ALREADY_DELETED_DELETE.getDescription());
    }

    ResponseEntity<String> deletePatient(String patientId) {
        // update url
        String deleteUrl = baseUrl + "/{id}";

        // API call
        return restTemplate.exchange(deleteUrl, HttpMethod.DELETE, null, String.class, patientId);
    }

    @Test
    void testGetPatients() {
        // test setup
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy/MM/dd");
        Patient patient1 = new Patient(null, "INT Test Patient 1", Date.valueOf(LocalDate.parse("2020/12/12", formatter)), "Female", null, "Chennai", "8907-1234-6579-2345", null, "1234567899", null, "Emergency Contact", "Mother", "9987654321",null,"TEST_CREATOR_SAMPLE",null, "TEST_CREATOR_SAMPLE",null,null, null);
        Patient patientToTest1 = patientRepository.save(patient1);
        // Make sure the created patient is cleanedup
        createdPatientIds.add(patientToTest1.id().toString());

        Patient patient2 = new Patient(null, "INT Test Patient 2", Date.valueOf(LocalDate.parse("2020/12/12", formatter)), "Male", null, "Chennai", "8907-1234-6579-2367", null, "1234567899", null, "Emergency Contact", "Mother", "9987654321",null,"TEST_CREATOR_SAMPLE",null, "TEST_CREATOR_SAMPLE",null,null, null);
        Patient patientToTest2 = patientRepository.save(patient2);
        // Make sure the created patient is cleanedup
        createdPatientIds.add(patientToTest2.id().toString());

        ResponseEntity<String> getResponse = restTemplate.exchange(baseUrl, HttpMethod.GET, null, String.class);

        // verification
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        String responseBody = getResponse.getBody();
        assertThat(responseBody).contains("INT Test Patient 1");
        assertThat(responseBody).contains("INT Test Patient 2");

        // delete patient 1
        patientRepository.softDelete(patientToTest1.id());

        // Test with deleted flag false
        getResponse = restTemplate.exchange(baseUrl + "?includeDeleted=False", HttpMethod.GET, null, String.class);

        // verification
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        responseBody = getResponse.getBody();
        assertThat(responseBody)
                .withFailMessage("deleted patients should not be fetched when includeDeleted is false")
                .doesNotContain("INT Test Patient 1");
        assertThat(responseBody).contains("INT Test Patient 2");

        // Test with deleted flag true
        getResponse = restTemplate.exchange(baseUrl + "?includeDeleted=True", HttpMethod.GET, null, String.class);

        // verification
        assertThat(getResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        responseBody = getResponse.getBody();
        assertThat(responseBody)
                .withFailMessage("deleted patients should be fetched when includeDeleted is true")
                .contains("INT Test Patient 1");
        assertThat(responseBody).contains("INT Test Patient 2");
    }

    private String extractPatientId(String responseBody) {
        // Logic to extract ID from the response JSON
        // Assuming the response contains a field "id"
        // hx-post="/patients/56"
        int idStartIndex = responseBody.indexOf("hx-post") + 19;
        int idEndIndex = responseBody.indexOf("\"", idStartIndex);
        return responseBody.substring(idStartIndex, idEndIndex).trim();
    }
}
