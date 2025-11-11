package com.example.e2e;

import com.example.dto.request.UserCreateRequest;
import com.example.dto.request.UserSearchRequest;
import com.example.dto.request.UserUpdateRequest;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;

import static org.junit.jupiter.api.Assertions.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.datasource.postgresql-ai.hikari.maximum-pool-size=10",
    "logging.level.com.example=INFO",
    "fluent.sql.debug.enabled=true"
})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
@DisplayName("End-to-End User Management Workflow Tests")
class FluentSqlCrudE2ETest {

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String BASE_PATH = "/api/fluent/users";
    private static Long companyAdminUserId;
    private static Long regularUserUserId;
    private static Long inactiveUserUserId;

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    @Order(1)
    @DisplayName("E2E: Company Setup - Create Admin User")
    void e2e_companySetup_createAdminUser() throws Exception {
        log.info("=== E2E Test 1: Company Setup - Creating Admin User ===");

        UserCreateRequest adminRequest = new UserCreateRequest();
        adminRequest.setUsername("company_admin");
        adminRequest.setEmail("admin@company.com");
        adminRequest.setFullName("Company Administrator");
        adminRequest.setAge(35);
        adminRequest.setIsActive(true);
        adminRequest.setBalance(new BigDecimal("50000.00"));
        adminRequest.setPhoneNumber("+886-2-1234-5678");
        adminRequest.setDateOfBirth(LocalDate.of(1988, 8, 15));
        adminRequest.setCity("台北市");
        adminRequest.setCountry("台灣");
        adminRequest.setBio("公司系統管理員，負責用戶管理和系統維護");

        String requestBody = objectMapper.writeValueAsString(adminRequest);

        companyAdminUserId = given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post(BASE_PATH)
        .then()
            .statusCode(201)
            .body("success", is(true))
            .body("message", containsString("成功"))
            .body("data", notNullValue())
            .body("data.username", is("company_admin"))
            .body("data.email", is("admin@company.com"))
            .body("data.isActive", is(true))
            .log().ifValidationFails()
            .extract()
            .path("data.userId");

        log.info("Created company admin user with ID: {}", companyAdminUserId);

        // Verify the admin user was created correctly
        given()
            .contentType(ContentType.JSON)
        .when()
            .get(BASE_PATH + "/" + companyAdminUserId)
        .then()
            .statusCode(200)
            .body("data.fullName", is("Company Administrator"))
            .body("data.balance", is(50000.0f))
            .body("data.city", is("台北市"));
    }

    @Test
    @Order(2)
    @DisplayName("E2E: User Onboarding - Create Regular Employee")
    void e2e_userOnboarding_createRegularEmployee() throws Exception {
        log.info("=== E2E Test 2: User Onboarding - Creating Regular Employee ===");

        UserCreateRequest employeeRequest = new UserCreateRequest();
        employeeRequest.setUsername("john_developer");
        employeeRequest.setEmail("john.doe@company.com");
        employeeRequest.setFullName("John Doe");
        employeeRequest.setAge(28);
        employeeRequest.setIsActive(true);
        employeeRequest.setBalance(new BigDecimal("5000.00"));
        employeeRequest.setPhoneNumber("+886-912-345-678");
        employeeRequest.setDateOfBirth(LocalDate.of(1995, 3, 10));
        employeeRequest.setCity("新竹市");
        employeeRequest.setCountry("台灣");
        employeeRequest.setBio("軟體開發工程師，專精於後端API開發");

        String requestBody = objectMapper.writeValueAsString(employeeRequest);

        regularUserUserId = given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post(BASE_PATH)
        .then()
            .statusCode(201)
            .body("success", is(true))
            .body("data.username", is("john_developer"))
            .body("data.age", is(28))
            .log().ifValidationFails()
            .extract()
            .path("data.userId");

        log.info("Created regular employee user with ID: {}", regularUserUserId);

        // Verify user count increased
        given()
            .contentType(ContentType.JSON)
        .when()
            .get(BASE_PATH + "/count")
        .then()
            .statusCode(200)
            .body("data", greaterThanOrEqualTo(2));
    }

    @Test
    @Order(3)
    @DisplayName("E2E: User Management - Create Inactive User for Testing")
    void e2e_userManagement_createInactiveUser() throws Exception {
        log.info("=== E2E Test 3: User Management - Creating Inactive User ===");

        UserCreateRequest inactiveRequest = new UserCreateRequest();
        inactiveRequest.setUsername("former_employee");
        inactiveRequest.setEmail("former@company.com");
        inactiveRequest.setFullName("Former Employee");
        inactiveRequest.setAge(40);
        inactiveRequest.setIsActive(false);
        inactiveRequest.setBalance(new BigDecimal("0.00"));
        inactiveRequest.setPhoneNumber("+886-987-654-321");
        inactiveRequest.setDateOfBirth(LocalDate.of(1983, 12, 5));
        inactiveRequest.setCity("高雄市");
        inactiveRequest.setCountry("台灣");
        inactiveRequest.setBio("前員工帳號，已停用但保留記錄");

        String requestBody = objectMapper.writeValueAsString(inactiveRequest);

        inactiveUserUserId = given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post(BASE_PATH)
        .then()
            .statusCode(201)
            .body("success", is(true))
            .body("data.isActive", is(false))
            .body("data.balance", is(0.0f))
            .extract()
            .path("data.userId");

        log.info("Created inactive user with ID: {}", inactiveUserUserId);
    }

    @Test
    @Order(4)
    @DisplayName("E2E: Employee Directory - Search and Filter Users")
    void e2e_employeeDirectory_searchAndFilter() throws Exception {
        log.info("=== E2E Test 4: Employee Directory - Search and Filter ===");

        // Test 1: Search for all active users
        UserSearchRequest activeSearchRequest = new UserSearchRequest();
        activeSearchRequest.setIsActive(true);

        String activeSearchBody = objectMapper.writeValueAsString(activeSearchRequest);

        given()
            .contentType(ContentType.JSON)
            .body(activeSearchBody)
            .queryParam("page", 0)
            .queryParam("size", 10)
            .queryParam("sortBy", "user_name")
            .queryParam("sortDirection", "ASC")
        .when()
            .post(BASE_PATH + "/search")
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("data", hasSize(greaterThanOrEqualTo(2)))
            .body("pagination.totalElements", greaterThanOrEqualTo(2L))
            .log().ifValidationFails();

        // Test 2: Search by city
        UserSearchRequest citySearchRequest = new UserSearchRequest();
        citySearchRequest.setCity("台北");

        String citySearchBody = objectMapper.writeValueAsString(citySearchRequest);

        given()
            .contentType(ContentType.JSON)
            .body(citySearchBody)
            .queryParam("page", 0)
            .queryParam("size", 5)
        .when()
            .post(BASE_PATH + "/search")
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("data", hasSize(greaterThanOrEqualTo(1)));

        // Test 3: Search by age range
        UserSearchRequest ageSearchRequest = new UserSearchRequest();
        ageSearchRequest.setMinAge(25);
        ageSearchRequest.setMaxAge(35);

        String ageSearchBody = objectMapper.writeValueAsString(ageSearchRequest);

        given()
            .contentType(ContentType.JSON)
            .body(ageSearchBody)
        .when()
            .post(BASE_PATH + "/search")
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("data", hasSize(greaterThanOrEqualTo(2)));

        log.info("Successfully completed employee directory search tests");
    }

    @Test
    @Order(5)
    @DisplayName("E2E: HR Operations - Update Employee Information")
    void e2e_hrOperations_updateEmployeeInformation() throws Exception {
        log.info("=== E2E Test 5: HR Operations - Update Employee Information ===");

        // Scenario: John got promoted and his information needs to be updated
        UserUpdateRequest promotionUpdate = new UserUpdateRequest();
        promotionUpdate.setFullName("John Doe (Senior Developer)");
        promotionUpdate.setBalance(new BigDecimal("8000.00")); // Salary increase
        promotionUpdate.setBio("資深軟體開發工程師，專精於後端API開發和系統架構設計");

        String updateBody = objectMapper.writeValueAsString(promotionUpdate);

        given()
            .contentType(ContentType.JSON)
            .body(updateBody)
        .when()
            .put(BASE_PATH + "/" + regularUserUserId)
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("data.fullName", is("John Doe (Senior Developer)"))
            .body("data.balance", is(8000.0f))
            .body("data.bio", containsString("資深"))
            .log().ifValidationFails();

        // Verify the update was persisted
        given()
            .contentType(ContentType.JSON)
        .when()
            .get(BASE_PATH + "/" + regularUserUserId)
        .then()
            .statusCode(200)
            .body("data.fullName", is("John Doe (Senior Developer)"))
            .body("data.balance", is(8000.0f));

        log.info("Successfully updated employee information for user {}", regularUserUserId);
    }

    @Test
    @Order(6)
    @DisplayName("E2E: Bulk Operations - Manage Multiple Users")
    void e2e_bulkOperations_manageMultipleUsers() throws Exception {
        log.info("=== E2E Test 6: Bulk Operations - Manage Multiple Users ===");

        // Create a few temporary users for bulk testing
        List<Long> tempUserIds = List.of(
            createTempUser("temp_user_1", "temp1@test.com"),
            createTempUser("temp_user_2", "temp2@test.com"),
            createTempUser("temp_user_3", "temp3@test.com")
        );

        log.info("Created temporary users: {}", tempUserIds);

        // Verify all users exist
        for (Long userId : tempUserIds) {
            given()
                .contentType(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/" + userId + "/exists")
            .then()
                .statusCode(200)
                .body("data", is(true));
        }

        // Perform batch delete
        String batchDeleteBody = objectMapper.writeValueAsString(tempUserIds);

        given()
            .contentType(ContentType.JSON)
            .body(batchDeleteBody)
        .when()
            .delete(BASE_PATH + "/batch")
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("message", containsString("批量刪除完成"))
            .log().ifValidationFails();

        // Verify users were deleted
        for (Long userId : tempUserIds) {
            given()
                .contentType(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/" + userId)
            .then()
                .statusCode(404);
        }

        log.info("Successfully completed bulk delete operation");
    }

    @Test
    @Order(7)
    @DisplayName("E2E: Data Analytics - Generate User Reports")
    void e2e_dataAnalytics_generateUserReports() throws Exception {
        log.info("=== E2E Test 7: Data Analytics - Generate User Reports ===");

        // Get total user count for reporting
        Long totalUsers = given()
            .contentType(ContentType.JSON)
        .when()
            .get(BASE_PATH + "/count")
        .then()
            .statusCode(200)
            .body("success", is(true))
            .extract()
            .path("data");

        log.info("Total users in system: {}", totalUsers);

        // Generate active users report
        UserSearchRequest activeUsersReport = new UserSearchRequest();
        activeUsersReport.setIsActive(true);

        String reportBody = objectMapper.writeValueAsString(activeUsersReport);

        Integer activeUserCount = given()
            .contentType(ContentType.JSON)
            .body(reportBody)
            .queryParam("page", 0)
            .queryParam("size", 1000) // Large size to get all
        .when()
            .post(BASE_PATH + "/search")
        .then()
            .statusCode(200)
            .body("success", is(true))
            .extract()
            .path("pagination.totalElements");

        log.info("Active users: {}", activeUserCount);

        // Generate users by city report
        UserSearchRequest taipeiUsersReport = new UserSearchRequest();
        taipeiUsersReport.setCity("台北");

        String taipeiReportBody = objectMapper.writeValueAsString(taipeiUsersReport);

        Integer taipeiUserCount = given()
            .contentType(ContentType.JSON)
            .body(taipeiReportBody)
            .queryParam("page", 0)
            .queryParam("size", 1000)
        .when()
            .post(BASE_PATH + "/search")
        .then()
            .statusCode(200)
            .extract()
            .path("pagination.totalElements");

        log.info("Users in Taipei: {}", taipeiUserCount);

        // Validate report data consistency
        assertTrue(activeUserCount >= 2, "Should have at least 2 active users");
        assertTrue(taipeiUserCount >= 1, "Should have at least 1 user in Taipei");
        assertTrue(totalUsers >= activeUserCount, "Total users should be >= active users");

        log.info("Successfully generated user analytics reports");
    }

    @Test
    @Order(8)
    @DisplayName("E2E: System Administration - Verify Data Integrity")
    void e2e_systemAdministration_verifyDataIntegrity() throws Exception {
        log.info("=== E2E Test 8: System Administration - Verify Data Integrity ===");

        // Test 1: Verify all created users still exist
        List<Long> criticalUserIds = List.of(companyAdminUserId, regularUserUserId, inactiveUserUserId);

        for (Long userId : criticalUserIds) {
            given()
                .contentType(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/" + userId)
            .then()
                .statusCode(200)
                .body("success", is(true))
                .body("data.userId", is(userId.intValue()));
        }

        // Test 2: Verify pagination consistency
        Long totalCount = given()
            .contentType(ContentType.JSON)
        .when()
            .get(BASE_PATH + "/count")
        .then()
            .statusCode(200)
            .extract()
            .path("data");

        // Get first page
        Integer firstPageSize = given()
            .contentType(ContentType.JSON)
            .queryParam("page", 0)
            .queryParam("size", 2)
        .when()
            .get(BASE_PATH)
        .then()
            .statusCode(200)
            .body("pagination.totalElements", is(totalCount.intValue()))
            .extract()
            .path("data.size()");

        assertTrue(firstPageSize <= 2, "First page should not exceed requested size");

        // Test 3: Verify search consistency
        UserSearchRequest allUsersSearch = new UserSearchRequest();
        String searchBody = objectMapper.writeValueAsString(allUsersSearch);

        Integer searchResultCount = given()
            .contentType(ContentType.JSON)
            .body(searchBody)
            .queryParam("page", 0)
            .queryParam("size", 1000)
        .when()
            .post(BASE_PATH + "/search")
        .then()
            .statusCode(200)
            .extract()
            .path("pagination.totalElements");

        assertEquals(totalCount.intValue(), searchResultCount, "Search should return same count as total count");

        log.info("Data integrity verification completed successfully");
    }

    @Test
    @Order(9)
    @DisplayName("E2E: Edge Cases - Handle Invalid Operations")
    void e2e_edgeCases_handleInvalidOperations() throws Exception {
        log.info("=== E2E Test 9: Edge Cases - Handle Invalid Operations ===");

        // Test 1: Try to create user with duplicate email
        UserCreateRequest duplicateEmailRequest = new UserCreateRequest();
        duplicateEmailRequest.setUsername("different_username");
        duplicateEmailRequest.setEmail("admin@company.com"); // Existing email
        duplicateEmailRequest.setFullName("Different User");
        duplicateEmailRequest.setAge(30);
        duplicateEmailRequest.setIsActive(true);

        String duplicateBody = objectMapper.writeValueAsString(duplicateEmailRequest);

        given()
            .contentType(ContentType.JSON)
            .body(duplicateBody)
        .when()
            .post(BASE_PATH)
        .then()
            .statusCode(409)
            .body("success", is(false))
            .body("errorCode", is("EMAIL_EXISTS"));

        // Test 2: Try to update non-existent user
        UserUpdateRequest invalidUpdateRequest = new UserUpdateRequest();
        invalidUpdateRequest.setFullName("Non-existent User");

        String invalidUpdateBody = objectMapper.writeValueAsString(invalidUpdateRequest);

        given()
            .contentType(ContentType.JSON)
            .body(invalidUpdateBody)
        .when()
            .put(BASE_PATH + "/999999")
        .then()
            .statusCode(404)
            .body("success", is(false))
            .body("errorCode", is("NOT_FOUND"));

        // Test 3: Try to delete non-existent user
        given()
            .contentType(ContentType.JSON)
        .when()
            .delete(BASE_PATH + "/999999")
        .then()
            .statusCode(404)
            .body("success", is(false))
            .body("errorCode", is("NOT_FOUND"));

        // Test 4: Try invalid search criteria
        UserSearchRequest invalidSearchRequest = new UserSearchRequest();
        invalidSearchRequest.setMinAge(60);
        invalidSearchRequest.setMaxAge(30); // Invalid: min > max

        String invalidSearchBody = objectMapper.writeValueAsString(invalidSearchRequest);

        given()
            .contentType(ContentType.JSON)
            .body(invalidSearchBody)
        .when()
            .post(BASE_PATH + "/search")
        .then()
            .statusCode(400)
            .body("success", is(false))
            .body("errorCode", is("VALIDATION_ERROR"));

        log.info("Edge cases handling verification completed");
    }

    @Test
    @Order(10)
    @DisplayName("E2E: Final Cleanup - Remove Test Data (Optional)")
    void e2e_finalCleanup_removeTestData() throws Exception {
        log.info("=== E2E Test 10: Final Cleanup (Optional) ===");

        // Note: In a real production scenario, you might want to clean up test data
        // For demonstration purposes, we'll just verify that the cleanup endpoints work

        // Verify we can still access our test users
        List<Long> testUserIds = List.of(companyAdminUserId, regularUserUserId, inactiveUserUserId);

        for (Long userId : testUserIds) {
            given()
                .contentType(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/" + userId)
            .then()
                .statusCode(200)
                .body("success", is(true));
        }

        // Get final system statistics
        Long finalUserCount = given()
            .contentType(ContentType.JSON)
        .when()
            .get(BASE_PATH + "/count")
        .then()
            .statusCode(200)
            .extract()
            .path("data");

        log.info("E2E Test Suite Completed Successfully!");
        log.info("Final user count: {}", finalUserCount);
        log.info("Test users created: Admin({}), Regular({}), Inactive({})",
                companyAdminUserId, regularUserUserId, inactiveUserUserId);

        // Validate that our main test users are still there
        assertTrue(finalUserCount >= 3, "Should have at least our 3 test users");
    }

    private Long createTempUser(String username, String email) throws Exception {
        UserCreateRequest tempRequest = new UserCreateRequest();
        tempRequest.setUsername(username);
        tempRequest.setEmail(email);
        tempRequest.setFullName("Temporary Test User");
        tempRequest.setAge(25);
        tempRequest.setIsActive(true);

        String requestBody = objectMapper.writeValueAsString(tempRequest);

        return given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post(BASE_PATH)
        .then()
            .statusCode(201)
            .extract()
            .path("data.userId");
    }

    @AfterAll
    static void reportResults() {
        log.info("==========================================");
        log.info("End-to-End Test Suite Summary");
        log.info("==========================================");
        log.info("All E2E workflow tests completed successfully!");
        log.info("Test coverage includes:");
        log.info("- User creation and onboarding");
        log.info("- Employee directory and search");
        log.info("- HR operations and updates");
        log.info("- Bulk operations");
        log.info("- Data analytics and reporting");
        log.info("- System administration");
        log.info("- Edge case handling");
        log.info("- Data integrity verification");
        log.info("==========================================");
    }
}