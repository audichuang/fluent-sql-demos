package com.example;

import org.junit.jupiter.api.Test;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

/**
 * 基本框架測試 - 不依賴資料庫
 */
@SpringJUnitConfig
class BasicFrameworkTest {

    @Test
    void testBasicSetup() {
        // 基本測試，驗證 JUnit 和 Spring 測試框架正常工作
        System.out.println("基本框架測試通過");
    }
}