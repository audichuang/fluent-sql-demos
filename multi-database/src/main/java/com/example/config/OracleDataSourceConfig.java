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
 * Oracle 資料源配置
 */
@Slf4j
@Configuration
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(
    name = "fluent.sql.instances.oracle-main.enabled",
    havingValue = "true",
    matchIfMissing = false
)
@EnableJpaRepositories(
    basePackages = "com.example.repository.oracle",
    entityManagerFactoryRef = "entityManagerFactoryOracleMain",
    transactionManagerRef = "transactionManagerOracleMain"
)
public class OracleDataSourceConfig {

    /**
     * Oracle 資料源配置
     */
    @Bean(name = "oracleDataSource")
    public DataSource oracleDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:oracle:thin:@192.168.31.247:1521/XEPDB1");
        config.setUsername("SYSTEM");
        config.setPassword("NewPass!123");
        config.setDriverClassName("oracle.jdbc.OracleDriver");

        // 連線池設定
        config.setMaximumPoolSize(20);
        config.setMinimumIdle(5);
        config.setConnectionTimeout(30000);
        config.setIdleTimeout(600000);
        config.setMaxLifetime(1800000);
        config.setLeakDetectionThreshold(60000);

        // 連線測試
        config.setConnectionTestQuery("SELECT 1 FROM DUAL");
        config.setValidationTimeout(3000);

        config.setPoolName("Oracle-HikariPool");

        log.info("配置 Oracle 資料源: 192.168.31.247:1521/XEPDB1");
        return new HikariDataSource(config);
    }

    /**
     * Oracle EntityManagerFactory
     */
    @Bean(name = "entityManagerFactoryOracleMain")
    public LocalContainerEntityManagerFactoryBean entityManagerFactoryOracleMain(
            EntityManagerFactoryBuilder builder,
            @Qualifier("oracleDataSource") DataSource dataSource,
            JpaProperties jpaProperties) {

        Map<String, Object> properties = new HashMap<>(jpaProperties.getProperties());
        properties.put("hibernate.dialect", "org.hibernate.dialect.OracleDialect");
        properties.put("hibernate.hbm2ddl.auto", "none");
        properties.put("hibernate.show_sql", true);
        properties.put("hibernate.format_sql", true);

        return builder
                .dataSource(dataSource)
                .packages("com.example.entity")
                .persistenceUnit("oracle-main")
                .properties(properties)
                .build();
    }

    /**
     * Oracle 事務管理器
     */
    @Bean(name = "transactionManagerOracleMain")
    public PlatformTransactionManager transactionManagerOracleMain(
            @Qualifier("entityManagerFactoryOracleMain") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}