package com.example;

import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.ComponentScan;

/**
 * FluentSQL 測試應用程式
 */
@Slf4j
@SpringBootApplication
@ComponentScan(basePackages = {
    "com.example",           // 應用程式套件
    "io.github.audichuang.fluentsql" // FluentSQL 框架
})
public class FluentSqlTestApplication {

    public static void main(String[] args) {
        log.info("====================================");
        log.info("啟動 FluentSQL 測試應用程式");
        log.info("====================================");

        SpringApplication.run(FluentSqlTestApplication.class, args);

        log.info("====================================");
        log.info("FluentSQL 測試應用程式啟動完成");
        log.info("====================================");
    }
}