package com.example.config;

import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 多資料源配置主檔案
 *
 * 導入各個資料庫的獨立配置：
 * - MySQL (主資料源)
 * - PostgreSQL
 * - SQL Server
 * - Oracle
 */
@Slf4j
@Configuration
@EnableTransactionManagement
@Import({
    MysqlDataSourceConfig.class,
    PostgresqlDataSourceConfig.class,
    PostgresqlAiDataSourceConfig.class,
    MssqlDataSourceConfig.class,
    OracleDataSourceConfig.class
})
public class DataSourceConfig {

    public DataSourceConfig() {
        log.info("初始化多資料源配置 - 支持 MySQL, PostgreSQL (Main + AI), SQL Server, Oracle");
    }
}