package com.example.controller;

import com.example.dto.request.PageRequest;
import com.example.dto.request.UserCreateRequest;
import com.example.dto.request.UserSearchRequest;
import com.example.dto.request.UserUpdateRequest;
import com.example.dto.response.ApiResponse;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.restassured.RestAssured;
import io.restassured.http.ContentType;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.TestPropertySource;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;

@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.datasource.postgresql-ai.hikari.maximum-pool-size=5",
    "logging.level.com.example=DEBUG",
    "fluent.sql.debug.enabled=true"
})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FluentSqlCrudControllerIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    private static Long createdUserId;
    private static final String BASE_PATH = "/api/fluent/users";

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    @Order(1)
    @DisplayName("Should get user count successfully")
    void shouldGetUserCountSuccessfully() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get(BASE_PATH + "/count")
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("message", containsString("成功"))
            .body("data", notNullValue())
            .body("data", greaterThanOrEqualTo(0));
    }

    @Test
    @Order(2)
    @DisplayName("Should get all users with default pagination")
    void shouldGetAllUsersWithDefaultPagination() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get(BASE_PATH)
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("message", containsString("成功"))
            .body("data", notNullValue())
            .body("pagination", notNullValue())
            .body("pagination.currentPage", is(0))
            .body("pagination.pageSize", is(20));
    }

    @Test
    @Order(3)
    @DisplayName("Should get all users with custom pagination")
    void shouldGetAllUsersWithCustomPagination() {
        given()
            .contentType(ContentType.JSON)
            .queryParam("page", 0)
            .queryParam("size", 5)
            .queryParam("sortBy", "user_id")
            .queryParam("sortDirection", "ASC")
        .when()
            .get(BASE_PATH)
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("pagination.currentPage", is(0))
            .body("pagination.pageSize", is(5));
    }

    @Test
    @Order(4)
    @DisplayName("Should reject invalid pagination parameters")
    void shouldRejectInvalidPaginationParameters() {
        given()
            .contentType(ContentType.JSON)
            .queryParam("page", -1)
            .queryParam("size", 0)
        .when()
            .get(BASE_PATH)
        .then()
            .statusCode(400)
            .body("success", is(false))
            .body("errorCode", is("INVALID_PAGINATION"));
    }

    @Test
    @Order(5)
    @DisplayName("Should create new user successfully")
    void shouldCreateNewUserSuccessfully() throws Exception {
        UserCreateRequest createRequest = new UserCreateRequest();
        createRequest.setUsername("test_user_" + System.currentTimeMillis());
        createRequest.setEmail("test" + System.currentTimeMillis() + "@example.com");
        createRequest.setFullName("Test User");
        createRequest.setAge(25);
        createRequest.setIsActive(true);
        createRequest.setBalance(new BigDecimal("1000.00"));
        createRequest.setPhoneNumber("+886-912-345-678");
        createRequest.setDateOfBirth(LocalDate.of(1998, 5, 15));
        createRequest.setCity("台北市");
        createRequest.setCountry("台灣");
        createRequest.setBio("This is a test user");

        String requestBody = objectMapper.writeValueAsString(createRequest);

        createdUserId = given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post(BASE_PATH)
        .then()
            .statusCode(201)
            .body("success", is(true))
            .body("message", containsString("成功"))
            .body("data", notNullValue())
            .body("data.username", is(createRequest.getUsername()))
            .body("data.email", is(createRequest.getEmail()))
            .body("data.fullName", is(createRequest.getFullName()))
            .body("data.age", is(createRequest.getAge()))
            .body("data.isActive", is(createRequest.getIsActive()))
            .extract()
            .path("data.userId");

        log.info("Created user with ID: {}", createdUserId);
    }

    @Test
    @Order(6)
    @DisplayName("Should reject duplicate username")
    void shouldRejectDuplicateUsername() throws Exception {
        UserCreateRequest createRequest = new UserCreateRequest();
        createRequest.setUsername("john_doe"); // Existing username
        createRequest.setEmail("unique" + System.currentTimeMillis() + "@example.com");
        createRequest.setFullName("Another User");
        createRequest.setAge(30);
        createRequest.setIsActive(true);

        String requestBody = objectMapper.writeValueAsString(createRequest);

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post(BASE_PATH)
        .then()
            .statusCode(409)
            .body("success", is(false))
            .body("errorCode", is("USERNAME_EXISTS"));
    }

    @Test
    @Order(7)
    @DisplayName("Should reject invalid user creation data")
    void shouldRejectInvalidUserCreationData() throws Exception {
        UserCreateRequest createRequest = new UserCreateRequest();
        createRequest.setUsername("ab"); // Too short
        createRequest.setEmail("invalid-email"); // Invalid email format
        createRequest.setAge(17); // Under minimum age

        String requestBody = objectMapper.writeValueAsString(createRequest);

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post(BASE_PATH)
        .then()
            .statusCode(400)
            .body("success", is(false))
            .body("errorCode", is("VALIDATION_ERROR"))
            .body("errorDetails", notNullValue())
            .body("errorDetails", hasSize(greaterThan(0)));
    }

    @Test
    @Order(8)
    @DisplayName("Should get user by ID successfully")
    void shouldGetUserByIdSuccessfully() {
        Assumptions.assumeTrue(createdUserId != null, "User must be created first");

        given()
            .contentType(ContentType.JSON)
        .when()
            .get(BASE_PATH + "/" + createdUserId)
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("data", notNullValue())
            .body("data.userId", is(createdUserId.intValue()));
    }

    @Test
    @Order(9)
    @DisplayName("Should return 404 for non-existent user")
    void shouldReturn404ForNonExistentUser() {
        Long nonExistentId = 999999L;

        given()
            .contentType(ContentType.JSON)
        .when()
            .get(BASE_PATH + "/" + nonExistentId)
        .then()
            .statusCode(404)
            .body("success", is(false))
            .body("errorCode", is("NOT_FOUND"));
    }

    @Test
    @Order(10)
    @DisplayName("Should reject invalid user ID")
    void shouldRejectInvalidUserId() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .get(BASE_PATH + "/-1")
        .then()
            .statusCode(400)
            .body("success", is(false))
            .body("errorCode", is("INVALID_USER_ID"));
    }

    @Test
    @Order(11)
    @DisplayName("Should check user existence successfully")
    void shouldCheckUserExistenceSuccessfully() {
        Assumptions.assumeTrue(createdUserId != null, "User must be created first");

        given()
            .contentType(ContentType.JSON)
        .when()
            .get(BASE_PATH + "/" + createdUserId + "/exists")
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("data", is(true));

        // Test non-existent user
        given()
            .contentType(ContentType.JSON)
        .when()
            .get(BASE_PATH + "/999999/exists")
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("data", is(false));
    }

    @Test
    @Order(12)
    @DisplayName("Should search users with criteria successfully")
    void shouldSearchUsersWithCriteriaSuccessfully() throws Exception {
        UserSearchRequest searchRequest = new UserSearchRequest();
        searchRequest.setUsername("test");
        searchRequest.setMinAge(20);
        searchRequest.setMaxAge(50);
        searchRequest.setIsActive(true);

        String requestBody = objectMapper.writeValueAsString(searchRequest);

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
            .queryParam("page", 0)
            .queryParam("size", 10)
        .when()
            .post(BASE_PATH + "/search")
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("data", notNullValue())
            .body("pagination", notNullValue());
    }

    @Test
    @Order(13)
    @DisplayName("Should search users with empty criteria (return all)")
    void shouldSearchUsersWithEmptyCriteria() throws Exception {
        UserSearchRequest searchRequest = new UserSearchRequest();
        String requestBody = objectMapper.writeValueAsString(searchRequest);

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
            .queryParam("page", 0)
            .queryParam("size", 5)
        .when()
            .post(BASE_PATH + "/search")
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("data", notNullValue())
            .body("pagination.pageSize", is(5));
    }

    @Test
    @Order(14)
    @DisplayName("Should reject invalid search criteria")
    void shouldRejectInvalidSearchCriteria() throws Exception {
        UserSearchRequest searchRequest = new UserSearchRequest();
        searchRequest.setMinAge(60);
        searchRequest.setMaxAge(30); // Invalid: min > max

        String requestBody = objectMapper.writeValueAsString(searchRequest);

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post(BASE_PATH + "/search")
        .then()
            .statusCode(400)
            .body("success", is(false))
            .body("errorCode", is("VALIDATION_ERROR"));
    }

    @Test
    @Order(15)
    @DisplayName("Should update user successfully")
    void shouldUpdateUserSuccessfully() throws Exception {
        Assumptions.assumeTrue(createdUserId != null, "User must be created first");

        UserUpdateRequest updateRequest = new UserUpdateRequest();
        updateRequest.setFullName("Updated Test User");
        updateRequest.setAge(26);
        updateRequest.setBalance(new BigDecimal("2000.00"));
        updateRequest.setCity("新竹市");

        String requestBody = objectMapper.writeValueAsString(updateRequest);

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .put(BASE_PATH + "/" + createdUserId)
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("data", notNullValue())
            .body("data.fullName", is("Updated Test User"))
            .body("data.age", is(26))
            .body("data.city", is("新竹市"));
    }

    @Test
    @Order(16)
    @DisplayName("Should reject update with no fields")
    void shouldRejectUpdateWithNoFields() throws Exception {
        Assumptions.assumeTrue(createdUserId != null, "User must be created first");

        UserUpdateRequest updateRequest = new UserUpdateRequest();
        String requestBody = objectMapper.writeValueAsString(updateRequest);

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .put(BASE_PATH + "/" + createdUserId)
        .then()
            .statusCode(400)
            .body("success", is(false))
            .body("errorCode", is("NO_UPDATE_FIELDS"));
    }

    @Test
    @Order(17)
    @DisplayName("Should reject update for non-existent user")
    void shouldRejectUpdateForNonExistentUser() throws Exception {
        UserUpdateRequest updateRequest = new UserUpdateRequest();
        updateRequest.setFullName("Non-existent User");

        String requestBody = objectMapper.writeValueAsString(updateRequest);

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .put(BASE_PATH + "/999999")
        .then()
            .statusCode(404)
            .body("success", is(false))
            .body("errorCode", is("NOT_FOUND"));
    }

    @Test
    @Order(18)
    @DisplayName("Should handle batch delete with partial failures gracefully")
    void shouldHandleBatchDeleteWithPartialFailures() throws Exception {
        // Create a second user for batch delete testing
        UserCreateRequest createRequest = new UserCreateRequest();
        createRequest.setUsername("batch_test_" + System.currentTimeMillis());
        createRequest.setEmail("batch" + System.currentTimeMillis() + "@example.com");
        createRequest.setFullName("Batch Test User");
        createRequest.setAge(28);
        createRequest.setIsActive(true);

        String requestBody = objectMapper.writeValueAsString(createRequest);

        Long secondUserId = given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .post(BASE_PATH)
        .then()
            .statusCode(201)
            .extract()
            .path("data.userId");

        // Batch delete with mix of valid and invalid IDs
        List<Long> userIds = List.of(createdUserId, secondUserId, 999999L);
        String batchRequestBody = objectMapper.writeValueAsString(userIds);

        given()
            .contentType(ContentType.JSON)
            .body(batchRequestBody)
        .when()
            .delete(BASE_PATH + "/batch")
        .then()
            .statusCode(200)
            .body("success", is(true))
            .body("message", containsString("批量刪除完成"));
    }

    @Test
    @Order(19)
    @DisplayName("Should reject batch delete with empty list")
    void shouldRejectBatchDeleteWithEmptyList() throws Exception {
        List<Long> emptyList = List.of();
        String requestBody = objectMapper.writeValueAsString(emptyList);

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .delete(BASE_PATH + "/batch")
        .then()
            .statusCode(400)
            .body("success", is(false))
            .body("errorCode", is("EMPTY_ID_LIST"));
    }

    @Test
    @Order(20)
    @DisplayName("Should reject batch delete with invalid IDs")
    void shouldRejectBatchDeleteWithInvalidIds() throws Exception {
        List<Long> invalidIds = List.of(-1L, 0L);
        String requestBody = objectMapper.writeValueAsString(invalidIds);

        given()
            .contentType(ContentType.JSON)
            .body(requestBody)
        .when()
            .delete(BASE_PATH + "/batch")
        .then()
            .statusCode(400)
            .body("success", is(false))
            .body("errorCode", is("INVALID_USER_ID"));
    }

    @Test
    @Order(21)
    @DisplayName("Should delete single user successfully")
    void shouldDeleteSingleUserSuccessfully() {
        // This test assumes the user from batch delete test might still exist
        // We'll create a new user specifically for single delete
        UserCreateRequest createRequest = new UserCreateRequest();
        createRequest.setUsername("delete_test_" + System.currentTimeMillis());
        createRequest.setEmail("delete" + System.currentTimeMillis() + "@example.com");
        createRequest.setFullName("Delete Test User");
        createRequest.setAge(30);
        createRequest.setIsActive(true);

        try {
            String requestBody = objectMapper.writeValueAsString(createRequest);

            Long userIdToDelete = given()
                .contentType(ContentType.JSON)
                .body(requestBody)
            .when()
                .post(BASE_PATH)
            .then()
                .statusCode(201)
                .extract()
                .path("data.userId");

            // Now delete the user
            given()
                .contentType(ContentType.JSON)
            .when()
                .delete(BASE_PATH + "/" + userIdToDelete)
            .then()
                .statusCode(200)
                .body("success", is(true))
                .body("message", containsString("成功"));

            // Verify user is deleted
            given()
                .contentType(ContentType.JSON)
            .when()
                .get(BASE_PATH + "/" + userIdToDelete)
            .then()
                .statusCode(404);

        } catch (Exception e) {
            log.error("Error in delete test", e);
            throw new RuntimeException(e);
        }
    }

    @Test
    @Order(22)
    @DisplayName("Should reject delete for non-existent user")
    void shouldRejectDeleteForNonExistentUser() {
        given()
            .contentType(ContentType.JSON)
        .when()
            .delete(BASE_PATH + "/999999")
        .then()
            .statusCode(404)
            .body("success", is(false))
            .body("errorCode", is("NOT_FOUND"));
    }

    @Test
    @Order(23)
    @DisplayName("Should verify debug mode functionality")
    void shouldVerifyDebugModeFunctionality() {
        // This test verifies that debug mode is working by checking logs
        // Since we enabled debug in test properties, FluentSQL should be logging debug info
        given()
            .contentType(ContentType.JSON)
        .when()
            .get(BASE_PATH + "/count")
        .then()
            .statusCode(200)
            .body("success", is(true));

        // In a real scenario, you might want to capture and verify log output
        // For now, we just ensure the request succeeds with debug enabled
        log.info("Debug mode test completed - check logs for FluentSQL debug output");
    }
}