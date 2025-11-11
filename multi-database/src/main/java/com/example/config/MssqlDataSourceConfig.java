package com.example.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.orm.jpa.JpaProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * SQL Server 資料源配置
 */
@Slf4j
@Configuration
@EnableJpaRepositories(
    basePackages = "com.example.repository.mssql",
    entityManagerFactoryRef = "entityManagerFactoryMssqlMain",
    transactionManagerRef = "transactionManagerMssqlMain"
)
public class MssqlDataSourceConfig {

    /**
     * SQL Server 資料源配置
     */
    @Bean(name = "mssqlDataSource")
    public DataSource mssqlDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:sqlserver://192.168.31.247:1434;databaseName=test_db;encrypt=false;trustServerCertificate=true");
        config.setUsername("sa");
        config.setPassword("Str0ng!Passw0rd");
        config.setDriverClassName("com.microsoft.sqlserver.jdbc.SQLServerDriver");

        // 連線池設定
        config.setMaximumPoolSize(20);
        config.setMinimumIdle(5);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        config.setLeakDetectionThreshold(60000);

        // 連線測試
        config.setConnectionTestQuery("SELECT 1");
        config.setValidationTimeout(3000);

        config.setPoolName("SQLServer-HikariPool");

        log.info("配置 SQL Server 資料源: 192.168.31.247:1434 (NAS - SQL Server 2022)");
        return new HikariDataSource(config);
    }

    /**
     * SQL Server EntityManagerFactory
     */
    @Bean(name = "entityManagerFactoryMssqlMain")
    public LocalContainerEntityManagerFactoryBean entityManagerFactoryMssqlMain(
            EntityManagerFactoryBuilder builder,
            @Qualifier("mssqlDataSource") DataSource dataSource,
            JpaProperties jpaProperties) {

        Map<String, Object> properties = new HashMap<>(jpaProperties.getProperties());
        properties.put("hibernate.dialect", "org.hibernate.dialect.SQLServerDialect");
        properties.put("hibernate.hbm2ddl.auto", "none");
        properties.put("hibernate.show_sql", true);
        properties.put("hibernate.format_sql", true);

        return builder
                .dataSource(dataSource)
                .packages("com.example.entity")
                .persistenceUnit("mssql-main")
                .properties(properties)
                .build();
    }

    /**
     * SQL Server 事務管理器
     */
    @Bean(name = "transactionManagerMssqlMain")
    public PlatformTransactionManager transactionManagerMssqlMain(
            @Qualifier("entityManagerFactoryMssqlMain") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}