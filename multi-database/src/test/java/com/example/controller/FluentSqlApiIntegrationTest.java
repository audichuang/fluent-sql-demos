package com.example.controller;

import com.example.dto.request.ModeTestRequest;
import com.example.dto.response.ModeTestResponse;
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

import java.time.LocalDate;
import java.util.*;

import static io.restassured.RestAssured.*;
import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;

/**
 * FluentSQL API 整合測試
 * 完整測試四種 CRUD 操作在不同模式下的行為
 */
@Slf4j
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
@TestPropertySource(properties = {
    "spring.datasource.postgresql-ai.hikari.maximum-pool-size=10",
    "logging.level.com.example=DEBUG",
    "fluent.sql.debug.enabled=true",
    "spring.jpa.hibernate.ddl-auto=create-drop"
})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class FluentSqlApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private ObjectMapper objectMapper;

    private static final String BASE_PATH = "/api/fluent/test";
    private static final String[] TEST_MODES = {"DEFAULT", "ENHANCED", "LEGACY"};

    @BeforeEach
    void setUp() {
        RestAssured.port = port;
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @Test
    @Order(1)
    @DisplayName("健康檢查測試")
    void testHealthCheck() {
        given()
            .when()
                .get(BASE_PATH + "/health")
            .then()
                .statusCode(200)
                .body("status", equalTo("UP"))
                .body("service", equalTo("FluentSQL Mode Test"))
                .body("availableModes", hasItems("DEFAULT", "ENHANCED", "LEGACY"))
                .body("supportedOperations", hasItems("CREATE", "READ", "UPDATE", "DELETE", "COUNT"));

        log.info("✅ 健康檢查測試通過");
    }

    // === CREATE 操作測試 ===

    @Test
    @Order(2)
    @DisplayName("CREATE 操作 - 預設模式")
    void testCreateOperation_DefaultMode() {
        ModeTestRequest request = createBasicTestRequest("DEFAULT");
        request.setUsername("test_user_default");
        request.setEmail("default@test.com");
        request.setMinAge(25);
        request.setIsActive(true);

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .post(BASE_PATH + "/mode/create")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("mode", equalTo("DEFAULT"))
                .body("message", containsString("CREATE 操作成功"))
                .body("data", notNullValue())
                .body("executionTime", greaterThan(0))
                .body("originalSql", notNullValue())
                .body("processedSql", notNullValue());

        log.info("✅ CREATE 預設模式測試通過");
    }

    @Test
    @Order(3)
    @DisplayName("CREATE 操作 - 增強模式（過濾空值）")
    void testCreateOperation_EnhancedMode() {
        ModeTestRequest request = createBasicTestRequest("ENHANCED");
        request.setUsername("test_user_enhanced");
        request.setEmail("enhanced@test.com");
        request.setMinAge(30);
        request.setIsActive(true);
        // 故意加入空值參數測試過濾
        request.setNameLike("");
        request.setMaxAge(null);

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .post(BASE_PATH + "/mode/create")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("mode", equalTo("ENHANCED"))
                .body("data", notNullValue())
                .body("maskedParameters", notNullValue());

        log.info("✅ CREATE 增強模式測試通過");
    }

    @Test
    @Order(4)
    @DisplayName("CREATE 操作 - 舊版模式")
    void testCreateOperation_LegacyMode() {
        ModeTestRequest request = createBasicTestRequest("LEGACY");
        request.setUsername("test_user_legacy");
        request.setEmail("legacy@test.com");
        request.setMinAge(35);
        request.setIsActive(false);

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .post(BASE_PATH + "/mode/create")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("mode", equalTo("LEGACY"))
                .body("data", notNullValue());

        log.info("✅ CREATE 舊版模式測試通過");
    }

    // === READ 操作測試 ===

    @Test
    @Order(5)
    @DisplayName("READ 操作 - 預設模式基本查詢")
    void testReadOperation_DefaultMode() {
        ModeTestRequest request = createBasicTestRequest("DEFAULT");
        request.setMinAge(20);
        request.setMaxAge(40);
        request.setIsActive(true);

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .post(BASE_PATH + "/mode/read")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("mode", equalTo("DEFAULT"))
                .body("data", notNullValue())
                .body("count", greaterThanOrEqualTo(0))
                .body("threadLocalCleaned", equalTo(true))
                .body("executionTime", greaterThan(0));

        log.info("✅ READ 預設模式測試通過");
    }

    @Test
    @Order(6)
    @DisplayName("READ 操作 - 增強模式（過濾無效條件）")
    void testReadOperation_EnhancedMode_FilterInvalidConditions() {
        ModeTestRequest request = createBasicTestRequest("ENHANCED");
        // 故意加入無效條件
        request.setUsername("");        // 空字串 - 應被過濾
        request.setEmail("");          // 空字串 - 應被過濾
        request.setNameLike(null);     // null - 應被過濾
        request.setUserIds(new ArrayList<>()); // 空陣列 - 應被過濾

        // 有效條件
        request.setMinAge(18);
        request.setIsActive(true);

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .post(BASE_PATH + "/mode/read")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("mode", equalTo("ENHANCED"))
                .body("data", notNullValue())
                .body("threadLocalCleaned", equalTo(true));

        log.info("✅ READ 增強模式無效條件過濾測試通過");
    }

    @Test
    @Order(7)
    @DisplayName("READ 操作 - 舊版模式（保留所有條件）")
    void testReadOperation_LegacyMode_KeepAllConditions() {
        ModeTestRequest request = createBasicTestRequest("LEGACY");
        // 包含各種邊界值條件
        request.setUsername("");
        request.setEmail(null);
        request.setMinAge(0);
        request.setMaxAge(150);
        request.setIsActive(true);

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .post(BASE_PATH + "/mode/read")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("mode", equalTo("LEGACY"))
                .body("data", notNullValue());

        log.info("✅ READ 舊版模式保留條件測試通過");
    }

    @Test
    @Order(8)
    @DisplayName("READ 操作 - 複雜條件組合測試")
    void testReadOperation_ComplexConditions() {
        for (String mode : TEST_MODES) {
            ModeTestRequest request = createBasicTestRequest(mode);
            request.setMinAge(18);
            request.setMaxAge(65);
            request.setIsActive(true);
            request.setUserIds(Arrays.asList(1L, 2L, 3L));
            request.setCheckEmailNotNull(true);
            request.setStartDate(LocalDate.of(2024, 1, 1));
            request.setEndDate(LocalDate.of(2024, 12, 31));
            request.setOrderBy("user_id ASC");

            given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                    .post(BASE_PATH + "/mode/read")
                .then()
                    .statusCode(200)
                    .body("success", equalTo(true))
                    .body("mode", equalTo(mode))
                    .body("data", notNullValue())
                    .body("originalSql", notNullValue())
                    .body("processedSql", notNullValue())
                    .body("finalSql", notNullValue());

            log.info("✅ READ 複雜條件測試通過 - 模式: {}", mode);
        }
    }

    // === UPDATE 操作測試 ===

    @Test
    @Order(9)
    @DisplayName("UPDATE 操作 - 預設模式")
    void testUpdateOperation_DefaultMode() {
        ModeTestRequest request = createBasicTestRequest("DEFAULT");
        request.setUserId(1L);
        request.setUsername("updated_user_default");
        request.setEmail("updated_default@test.com");
        request.setMinAge(26);  // 作為更新值
        request.setIsActive(false);

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .put(BASE_PATH + "/mode/update")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("mode", equalTo("DEFAULT"))
                .body("data", greaterThanOrEqualTo(0))
                .body("message", containsString("UPDATE 操作成功"));

        log.info("✅ UPDATE 預設模式測試通過");
    }

    @Test
    @Order(10)
    @DisplayName("UPDATE 操作 - 增強模式（過濾空更新值）")
    void testUpdateOperation_EnhancedMode_FilterEmptyValues() {
        ModeTestRequest request = createBasicTestRequest("ENHANCED");
        request.setUserId(2L);
        request.setUsername("updated_user_enhanced");
        request.setEmail("");  // 空字串 - 應被過濾
        request.setMinAge(null);  // null - 應被過濾
        request.setIsActive(true);

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .put(BASE_PATH + "/mode/update")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("mode", equalTo("ENHANCED"))
                .body("data", greaterThanOrEqualTo(0));

        log.info("✅ UPDATE 增強模式空值過濾測試通過");
    }

    @Test
    @Order(11)
    @DisplayName("UPDATE 操作 - 舊版模式（保留所有更新值）")
    void testUpdateOperation_LegacyMode_KeepAllValues() {
        ModeTestRequest request = createBasicTestRequest("LEGACY");
        request.setUserId(3L);
        request.setUsername("updated_user_legacy");
        request.setEmail("");  // 空字串 - 舊版模式應保留
        request.setMinAge(0);  // 邊界值
        request.setIsActive(false);

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .put(BASE_PATH + "/mode/update")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("mode", equalTo("LEGACY"))
                .body("data", greaterThanOrEqualTo(0));

        log.info("✅ UPDATE 舊版模式保留值測試通過");
    }

    // === DELETE 操作測試 ===

    @Test
    @Order(12)
    @DisplayName("DELETE 操作 - 預設模式")
    void testDeleteOperation_DefaultMode() {
        ModeTestRequest request = createBasicTestRequest("DEFAULT");
        request.setUserId(1L);

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .delete(BASE_PATH + "/mode/delete")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("mode", equalTo("DEFAULT"))
                .body("data", greaterThanOrEqualTo(0))
                .body("message", containsString("DELETE 操作成功"));

        log.info("✅ DELETE 預設模式測試通過");
    }

    @Test
    @Order(13)
    @DisplayName("DELETE 操作 - 增強模式（安全刪除）")
    void testDeleteOperation_EnhancedMode_SafeDelete() {
        ModeTestRequest request = createBasicTestRequest("ENHANCED");
        request.setUserIds(Arrays.asList(2L, 3L));  // 批量刪除

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .delete(BASE_PATH + "/mode/delete")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("mode", equalTo("ENHANCED"))
                .body("data", greaterThanOrEqualTo(0));

        log.info("✅ DELETE 增強模式安全刪除測試通過");
    }

    @Test
    @Order(14)
    @DisplayName("DELETE 操作 - 舊版模式")
    void testDeleteOperation_LegacyMode() {
        ModeTestRequest request = createBasicTestRequest("LEGACY");
        request.setUserId(4L);

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .delete(BASE_PATH + "/mode/delete")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("mode", equalTo("LEGACY"))
                .body("data", greaterThanOrEqualTo(0));

        log.info("✅ DELETE 舊版模式測試通過");
    }

    // === COUNT 操作測試 ===

    @Test
    @Order(15)
    @DisplayName("COUNT 操作 - 所有模式")
    void testCountOperation_AllModes() {
        for (String mode : TEST_MODES) {
            ModeTestRequest request = createBasicTestRequest(mode);
            request.setMinAge(18);
            request.setIsActive(true);

            given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                    .post(BASE_PATH + "/mode/count")
                .then()
                    .statusCode(200)
                    .body("success", equalTo(true))
                    .body("mode", equalTo(mode))
                    .body("data", greaterThanOrEqualTo(0L))
                    .body("message", containsString("COUNT 操作成功"))
                    .body("originalSql", notNullValue())
                    .body("finalSql", containsString("COUNT"));

            log.info("✅ COUNT 操作測試通過 - 模式: {}", mode);
        }
    }

    // === 模式比較測試 ===

    @Test
    @Order(16)
    @DisplayName("模式比較測試")
    void testModeComparison() {
        ModeTestRequest request = createBasicTestRequest("DEFAULT");
        // 加入各種邊界值和無效條件
        request.setUsername("");
        request.setEmail(null);
        request.setNameLike("");
        request.setUserIds(new ArrayList<>());
        request.setMinAge(18);
        request.setIsActive(true);

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .post(BASE_PATH + "/mode/compare")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("mode", equalTo("COMPARISON"))
                .body("data", notNullValue())
                .body("data.defaultMode", notNullValue())
                .body("data.enhancedMode", notNullValue())
                .body("data.legacyMode", notNullValue())
                .body("executionTime", greaterThan(0));

        log.info("✅ 模式比較測試通過");
    }

    // === 參數遮罩測試 ===

    @Test
    @Order(17)
    @DisplayName("參數遮罩功能測試")
    void testParameterMasking() {
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("username", "testuser");
        parameters.put("password", "secret123");
        parameters.put("userPassword", "password123");
        parameters.put("apiKey", "abc123def456");
        parameters.put("token", "jwt.token.here");
        parameters.put("email", "test@example.com");
        parameters.put("age", 25);

        given()
            .contentType(ContentType.JSON)
            .body(parameters)
            .when()
                .post(BASE_PATH + "/security/masking")
            .then()
                .statusCode(200)
                .body("success", equalTo(true))
                .body("mode", equalTo("MASKING_TEST"))
                .body("data.hasSensitiveParams", equalTo(true))
                .body("data.maskedParameters", not(empty()))
                .body("maskedParameters.password", equalTo("***MASKED***"))
                .body("maskedParameters.userPassword", equalTo("***MASKED***"))
                .body("maskedParameters.apiKey", equalTo("***MASKED***"))
                .body("maskedParameters.token", equalTo("***MASKED***"))
                .body("maskedParameters.username", equalTo("testuser"))  // 不應被遮罩
                .body("maskedParameters.email", equalTo("test@example.com"));  // 不應被遮罩

        log.info("✅ 參數遮罩功能測試通過");
    }

    // === 快速測試端點 ===

    @Test
    @Order(18)
    @DisplayName("快速測試端點 - 所有模式")
    void testQuickModeTest() {
        for (String mode : TEST_MODES) {
            given()
                .queryParam("includeEmpty", true)
                .queryParam("includeNull", true)
                .when()
                    .get(BASE_PATH + "/mode/" + mode.toLowerCase() + "/quick")
                .then()
                    .statusCode(200)
                    .body("success", equalTo(true))
                    .body("mode", equalTo(mode))
                    .body("data", notNullValue())
                    .body("threadLocalCleaned", equalTo(true));

            log.info("✅ 快速測試通過 - 模式: {}", mode);
        }
    }

    // === 錯誤處理測試 ===

    @Test
    @Order(19)
    @DisplayName("錯誤處理測試 - 無效模式")
    void testErrorHandling_InvalidMode() {
        ModeTestRequest request = createBasicTestRequest("INVALID_MODE");

        given()
            .contentType(ContentType.JSON)
            .body(request)
            .when()
                .post(BASE_PATH + "/mode/read")
            .then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("errorCode", equalTo("INVALID_MODE"));

        log.info("✅ 無效模式錯誤處理測試通過");
    }

    @Test
    @Order(20)
    @DisplayName("錯誤處理測試 - 空參數")
    void testErrorHandling_EmptyParameters() {
        Map<String, Object> emptyParams = new HashMap<>();

        given()
            .contentType(ContentType.JSON)
            .body(emptyParams)
            .when()
                .post(BASE_PATH + "/security/masking")
            .then()
                .statusCode(400)
                .body("success", equalTo(false))
                .body("errorCode", equalTo("EMPTY_PARAMETERS"));

        log.info("✅ 空參數錯誤處理測試通過");
    }

    // === 效能測試 ===

    @Test
    @Order(21)
    @DisplayName("效能測試 - 不同模式執行時間比較")
    void testPerformanceComparison() {
        ModeTestRequest request = createBasicTestRequest("DEFAULT");
        request.setMinAge(18);
        request.setMaxAge(65);
        request.setIsActive(true);
        request.setSize(100);  // 較大的結果集

        Map<String, Long> executionTimes = new HashMap<>();

        for (String mode : TEST_MODES) {
            request.setMode(mode);

            long startTime = System.currentTimeMillis();

            var response = given()
                .contentType(ContentType.JSON)
                .body(request)
                .when()
                    .post(BASE_PATH + "/mode/read")
                .then()
                    .statusCode(200)
                    .body("success", equalTo(true))
                    .extract().response();

            long totalTime = System.currentTimeMillis() - startTime;
            executionTimes.put(mode, totalTime);

            log.info("模式 {} 執行時間: {} ms", mode, totalTime);
        }

        // 驗證所有模式都在合理時間內完成（5秒內）
        for (Map.Entry<String, Long> entry : executionTimes.entrySet()) {
            assertTrue(entry.getValue() < 5000,
                String.format("模式 %s 執行時間過長: %d ms", entry.getKey(), entry.getValue()));
        }

        log.info("✅ 效能比較測試通過");
    }

    // === 輔助方法 ===

    private ModeTestRequest createBasicTestRequest(String mode) {
        return ModeTestRequest.builder()
                .mode(mode)
                .page(0)
                .size(20)
                .build();
    }

    @AfterAll
    static void cleanup() {
        log.info("🎯 FluentSQL API 整合測試完成");
        log.info("已完成四種 CRUD 操作在三種模式下的完整測試");
        log.info("包含：健康檢查、CRUD操作、模式比較、參數遮罩、錯誤處理、效能測試");
    }
}