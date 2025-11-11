package com.example;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Spring Boot 應用程式整合測試
 */
@SpringBootTest
@ActiveProfiles("test")
class FluentSqlTestApplicationTests {

    @Test
    void contextLoads() {
        // 驗證 Spring Context 是否正確載入
    }
}