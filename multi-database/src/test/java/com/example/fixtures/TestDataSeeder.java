package com.example.fixtures;

import io.github.audichuang.fluentsql.FluentSql;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Slf4j
@Component
@RequiredArgsConstructor
public class TestDataSeeder {

    private final FluentSql fluentSql;

    /**
     * 清理所有測試數據
     */
    public void cleanAllTestData() {
        try {
            log.info("Cleaning all test data...");

            int deletedCount = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/deleteAllTestUsers")
                    .debug()
                    .execute();

            log.info("Cleaned {} test user records", deletedCount);

        } catch (Exception e) {
            log.error("Error cleaning test data", e);
            throw new RuntimeException("Failed to clean test data", e);
        }
    }

    /**
     * 創建基礎測試數據
     */
    public List<Long> seedBasicTestData() {
        try {
            log.info("Seeding basic test data...");

            List<Long> userIds = new ArrayList<>();

            // 創建管理員用戶
            Long adminId = createUser(
                    "admin_test",
                    "admin@test.com",
                    "Test Administrator",
                    35,
                    true,
                    new BigDecimal("100000.00")
            );
            userIds.add(adminId);

            // 創建普通用戶
            Long userId1 = createUser(
                    "john_doe",
                    "john@test.com",
                    "John Doe",
                    28,
                    true,
                    new BigDecimal("5000.00")
            );
            userIds.add(userId1);

            Long userId2 = createUser(
                    "jane_smith",
                    "jane@test.com",
                    "Jane Smith",
                    32,
                    true,
                    new BigDecimal("6000.00")
            );
            userIds.add(userId2);

            // 創建非活躍用戶
            Long inactiveId = createUser(
                    "inactive_user",
                    "inactive@test.com",
                    "Inactive User",
                    45,
                    false,
                    new BigDecimal("0.00")
            );
            userIds.add(inactiveId);

            log.info("Basic test data seeded successfully. Created {} users", userIds.size());
            return userIds;

        } catch (Exception e) {
            log.error("Error seeding basic test data", e);
            throw new RuntimeException("Failed to seed basic test data", e);
        }
    }

    /**
     * 創建大量測試數據（用於性能測試）
     */
    public List<Long> seedLargeTestDataset(int userCount) {
        try {
            log.info("Seeding large test dataset with {} users...", userCount);

            List<Long> userIds = new ArrayList<>();

            for (int i = 0; i < userCount; i++) {
                String username = "perf_user_" + String.format("%04d", i);
                String email = "perf" + i + "@test.com";
                String fullName = "Performance Test User " + i;
                int age = 20 + (i % 50); // Ages between 20-69
                boolean isActive = i % 10 != 0; // 90% active users
                BigDecimal balance = new BigDecimal((1000 + i * 100) + ".00");

                Long userId = createUser(username, email, fullName, age, isActive, balance);
                userIds.add(userId);

                if (i % 100 == 0) {
                    log.debug("Created {} users so far...", i + 1);
                }
            }

            log.info("Large test dataset seeded successfully. Created {} users", userIds.size());
            return userIds;

        } catch (Exception e) {
            log.error("Error seeding large test dataset", e);
            throw new RuntimeException("Failed to seed large test dataset", e);
        }
    }

    /**
     * 創建多樣化測試數據（包含各種邊界情況）
     */
    public List<Long> seedDiverseTestData() {
        try {
            log.info("Seeding diverse test data...");

            List<Long> userIds = new ArrayList<>();

            // 邊界年齡測試
            Long minAgeUser = createUser(
                    "min_age_user",
                    "minage@test.com",
                    "Minimum Age User",
                    18,
                    true,
                    new BigDecimal("1000.00")
            );
            userIds.add(minAgeUser);

            Long maxAgeUser = createUser(
                    "max_age_user",
                    "maxage@test.com",
                    "Maximum Age User",
                    120,
                    true,
                    new BigDecimal("50000.00")
            );
            userIds.add(maxAgeUser);

            // 零餘額用戶
            Long zeroBalanceUser = createUser(
                    "zero_balance",
                    "zero@test.com",
                    "Zero Balance User",
                    30,
                    true,
                    new BigDecimal("0.00")
            );
            userIds.add(zeroBalanceUser);

            // 高餘額用戶
            Long highBalanceUser = createUser(
                    "millionaire",
                    "rich@test.com",
                    "Millionaire User",
                    55,
                    true,
                    new BigDecimal("1000000.00")
            );
            userIds.add(highBalanceUser);

            // 特殊字符用戶名測試
            Long specialCharUser = createUser(
                    "user_with_underscores",
                    "special@test.com",
                    "User With Underscores",
                    25,
                    true,
                    new BigDecimal("2500.00")
            );
            userIds.add(specialCharUser);

            // 長名稱用戶
            Long longNameUser = createUser(
                    "very_long_username_for_testing",
                    "longname@test.com",
                    "User With Very Long Full Name For Testing Purposes",
                    40,
                    true,
                    new BigDecimal("3000.00")
            );
            userIds.add(longNameUser);

            // 不同城市的用戶
            Long taipeiUser = createUserWithLocation(
                    "taipei_user",
                    "taipei@test.com",
                    "Taipei User",
                    30,
                    true,
                    new BigDecimal("5000.00"),
                    "台北市",
                    "台灣"
            );
            userIds.add(taipeiUser);

            Long kaohsiungUser = createUserWithLocation(
                    "kaohsiung_user",
                    "kaohsiung@test.com",
                    "Kaohsiung User",
                    28,
                    true,
                    new BigDecimal("4500.00"),
                    "高雄市",
                    "台灣"
            );
            userIds.add(kaohsiungUser);

            log.info("Diverse test data seeded successfully. Created {} users", userIds.size());
            return userIds;

        } catch (Exception e) {
            log.error("Error seeding diverse test data", e);
            throw new RuntimeException("Failed to seed diverse test data", e);
        }
    }

    /**
     * 創建搜索測試專用數據
     */
    public List<Long> seedSearchTestData() {
        try {
            log.info("Seeding search test data...");

            List<Long> userIds = new ArrayList<>();

            // 年齡範圍測試數據
            for (int age = 20; age <= 60; age += 10) {
                Long userId = createUser(
                        "age_" + age + "_user",
                        "age" + age + "@test.com",
                        "User Age " + age,
                        age,
                        true,
                        new BigDecimal((age * 100) + ".00")
                );
                userIds.add(userId);
            }

            // 不同活躍狀態
            for (int i = 0; i < 5; i++) {
                Long activeUserId = createUser(
                        "active_search_" + i,
                        "active" + i + "@search.com",
                        "Active Search User " + i,
                        25 + i,
                        true,
                        new BigDecimal("3000.00")
                );
                userIds.add(activeUserId);

                Long inactiveUserId = createUser(
                        "inactive_search_" + i,
                        "inactive" + i + "@search.com",
                        "Inactive Search User " + i,
                        30 + i,
                        false,
                        new BigDecimal("1000.00")
                );
                userIds.add(inactiveUserId);
            }

            // 不同餘額範圍
            Long lowBalanceUser = createUser(
                    "low_balance_search",
                    "low@search.com",
                    "Low Balance Search User",
                    25,
                    true,
                    new BigDecimal("500.00")
            );
            userIds.add(lowBalanceUser);

            Long mediumBalanceUser = createUser(
                    "medium_balance_search",
                    "medium@search.com",
                    "Medium Balance Search User",
                    30,
                    true,
                    new BigDecimal("5000.00")
            );
            userIds.add(mediumBalanceUser);

            Long highBalanceUser = createUser(
                    "high_balance_search",
                    "high@search.com",
                    "High Balance Search User",
                    35,
                    true,
                    new BigDecimal("50000.00")
            );
            userIds.add(highBalanceUser);

            log.info("Search test data seeded successfully. Created {} users", userIds.size());
            return userIds;

        } catch (Exception e) {
            log.error("Error seeding search test data", e);
            throw new RuntimeException("Failed to seed search test data", e);
        }
    }

    /**
     * 驗證測試數據完整性
     */
    public boolean validateTestData(List<Long> expectedUserIds) {
        try {
            log.info("Validating test data integrity...");

            // 檢查總用戶數
            Long totalCount = fluentSql
                    .from("postgresql-ai")
                    .sqlFile("postgresql/userCount")
                    .debug()
                    .count();

            log.info("Total users in database: {}", totalCount);

            // 檢查每個期望的用戶是否存在
            int foundUsers = 0;
            for (Long userId : expectedUserIds) {
                try {
                    Long count = fluentSql
                            .from("postgresql-ai")
                            .sqlFile("postgresql/userExistsById")
                            .param("userId", userId)
                            .debug()
                            .count();

                    if (count != null && count > 0) {
                        foundUsers++;
                    } else {
                        log.warn("Expected user {} not found", userId);
                    }
                } catch (Exception e) {
                    log.warn("Error checking user {}: {}", userId, e.getMessage());
                }
            }

            boolean isValid = foundUsers == expectedUserIds.size();
            log.info("Validation result: {}/{} users found. Valid: {}",
                    foundUsers, expectedUserIds.size(), isValid);

            return isValid;

        } catch (Exception e) {
            log.error("Error validating test data", e);
            return false;
        }
    }

    private Long createUser(String username, String email, String fullName,
                           int age, boolean isActive, BigDecimal balance) {
        List<Map<String, Object>> result = fluentSql
                .from("postgresql-ai")
                .sqlFile("postgresql/userCreate")
                .param("username", username)
                .param("email", email)
                .param("fullName", fullName)
                .param("age", age)
                .param("isActive", isActive)
                .param("balance", balance)
                .param("phoneNumber", "+886-912-345-678")
                .param("dateOfBirth", null)
                .param("city", "台北市")
                .param("country", "台灣")
                .param("bio", "Test user created by seeder")
                .param("createdAt", LocalDateTime.now())
                .param("updatedAt", LocalDateTime.now())
                .debug()
                .getList();

        return ((Number) result.get(0).get("user_id")).longValue();
    }

    private Long createUserWithLocation(String username, String email, String fullName,
                                       int age, boolean isActive, BigDecimal balance,
                                       String city, String country) {
        List<Map<String, Object>> result = fluentSql
                .from("postgresql-ai")
                .sqlFile("postgresql/userCreate")
                .param("username", username)
                .param("email", email)
                .param("fullName", fullName)
                .param("age", age)
                .param("isActive", isActive)
                .param("balance", balance)
                .param("phoneNumber", "+886-912-345-678")
                .param("dateOfBirth", null)
                .param("city", city)
                .param("country", country)
                .param("bio", "Test user from " + city)
                .param("createdAt", LocalDateTime.now())
                .param("updatedAt", LocalDateTime.now())
                .debug()
                .getList();

        return ((Number) result.get(0).get("user_id")).longValue();
    }
}