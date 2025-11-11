package com.example.service;

import com.example.entity.User;
import io.github.audichuang.fluentsql.FluentSql;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

/**
 * FluentSQL 測試服務整合測試
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional("transactionManagerMysql")
class FluentSqlTestServiceTest {

    @Autowired
    private FluentSqlTestService testService;

    @Autowired
    private FluentSql fluentSql;

    private User testUser;

    @BeforeEach
    void setUp() {
        // 準備測試資料
        prepareTestData();
    }

    @Test
    void testFluentSqlBeanExists() {
        assertNotNull(fluentSql, "FluentSql bean 應該存在");
        assertNotNull(testService, "FluentSqlTestService bean 應該存在");
    }

    @Test
    void testBasicQuery() {
        // 測試基本查詢功能
        assertDoesNotThrow(() -> {
            List<User> users = testService.findActiveUsers();
            assertNotNull(users, "查詢結果不應為 null");
        });
    }

    @Test
    void testNativeSqlQuery() {
        // 測試原生 SQL 查詢
        assertDoesNotThrow(() -> {
            List<Map<String, Object>> users = testService.findUsersWithNativeSQL(18);
            assertNotNull(users, "查詢結果不應為 null");
        });
    }

    @Test
    void testParameterizedQuery() {
        // 測試參數化查詢
        assertDoesNotThrow(() -> {
            List<User> users = testService.findUsersByConditions(true, 18, 65, null);
            assertNotNull(users, "查詢結果不應為 null");
        });
    }

    @Test
    void testCountQuery() {
        // 測試計數查詢
        assertDoesNotThrow(() -> {
            long count = testService.countActiveUsers();
            assertTrue(count >= 0, "計數結果應該大於等於 0");
        });
    }

    @Test
    void testExistsQuery() {
        // 測試存在性查詢
        assertDoesNotThrow(() -> {
            boolean exists = testService.userExists("test_user_" + System.currentTimeMillis());
            // 這個用戶應該不存在
            assertFalse(exists, "不存在的用戶應該返回 false");
        });
    }

    @Test
    void testInsertOperation() {
        // 測試插入操作
        String username = "test_user_" + System.currentTimeMillis();
        String email = username + "@test.com";

        assertDoesNotThrow(() -> {
            int affected = testService.insertUser(username, email, "Test User", 25);
            assertEquals(1, affected, "插入操作應該影響 1 筆資料");

            // 驗證插入是否成功
            boolean exists = testService.userExists(username);
            assertTrue(exists, "插入的用戶應該存在");
        });
    }

    @Test
    void testUpdateOperation() {
        // 先插入一個測試用戶
        String username = "test_user_for_update_" + System.currentTimeMillis();
        String email = username + "@test.com";

        assertDoesNotThrow(() -> {
            testService.insertUser(username, email, "Test User", 30);

            // 查詢用戶 ID
            Optional<User> userOpt = fluentSql
                    .from("mysql")
                    .nativeSql("SELECT * FROM users WHERE username = :username")
                    .param("username", username)
                    .as(User.class)
                    .getOne();

            assertTrue(userOpt.isPresent(), "插入的用戶應該存在");

            User user = userOpt.get();
            BigDecimal newBalance = new BigDecimal("1000.50");

            // 測試更新操作
            int affected = testService.updateUserBalance(user.getId(), newBalance);
            assertEquals(1, affected, "更新操作應該影響 1 筆資料");
        });
    }

    @Test
    void testStatisticsQuery() {
        // 測試統計查詢
        assertDoesNotThrow(() -> {
            Optional<Map<String, Object>> stats = testService.getOrderStatistics(
                    null,
                    LocalDateTime.now().minusDays(30),
                    LocalDateTime.now()
            );
            // 統計可能為空，但不應該拋出異常
            assertNotNull(stats, "統計查詢結果不應為 null");
        });
    }

    @Test
    void testTrimFunction() {
        // 測試 trim 功能
        assertDoesNotThrow(() -> {
            List<User> users = testService.findUsersWithTrim();
            assertNotNull(users, "Trim 查詢結果不應為 null");
        });
    }

    @Test
    void testCrossDatabaseOperations() {
        // 測試跨資料庫操作（僅測試不拋出異常）
        assertDoesNotThrow(() -> {
            testService.demonstrateCrossDatabaseOperations();
        });
    }

    /**
     * 準備測試資料
     */
    private void prepareTestData() {
        // 這裡可以插入一些測試資料
        // 由於我們使用 @Transactional，測試結束後會自動回滾
        try {
            String username = "test_base_user_" + System.currentTimeMillis();
            testService.insertUser(
                    username,
                    username + "@test.com",
                    "Base Test User",
                    25
            );
        } catch (Exception e) {
            // 如果插入失敗，可能是因為表還不存在，這在測試中是可以接受的
            System.out.println("準備測試資料時發生錯誤: " + e.getMessage());
        }
    }
}