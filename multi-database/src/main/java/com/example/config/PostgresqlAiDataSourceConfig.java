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
 * PostgreSQL AI 資料源配置
 * 連接到 192.168.31.105:5444/fluent_sql_test
 */
@Slf4j
@Configuration
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(
    name = "fluent.sql.instances.postgresql-ai.enabled",
    havingValue = "true",
    matchIfMissing = false
)
@EnableJpaRepositories(
    basePackages = "com.example.repository.postgresqlai",
    entityManagerFactoryRef = "entityManagerFactoryPostgresqlAi",
    transactionManagerRef = "transactionManagerPostgresqlAi"
)
public class PostgresqlAiDataSourceConfig {

    /**
     * PostgreSQL AI 資料源配置
     */
    @Bean(name = "postgresqlAiDataSource")
    public DataSource postgresqlAiDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://192.168.31.105:5444/fluent_sql_test");
        config.setUsername("root");
        config.setPassword("VZq9rWbC3oJYFYdDrjT6edewVHQEKNCBWPDnyqxKyzMTE3CoozBrWnYsi6KkpwKujcFKDytQCrxhTbcxsAB2vswcVgQc9ieYvtpP");
        config.setDriverClassName("org.postgresql.Driver");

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

        config.setPoolName("PostgreSQL-AI-HikariPool");

        log.info("配置 PostgreSQL AI 資料源: 192.168.31.105:5444/fluent_sql_test");
        return new HikariDataSource(config);
    }

    /**
     * PostgreSQL AI EntityManagerFactory
     */
    @Bean(name = "entityManagerFactoryPostgresqlAi")
    public LocalContainerEntityManagerFactoryBean entityManagerFactoryPostgresqlAi(
            EntityManagerFactoryBuilder builder,
            @Qualifier("postgresqlAiDataSource") DataSource dataSource,
            JpaProperties jpaProperties) {

        Map<String, Object> properties = new HashMap<>(jpaProperties.getProperties());
        properties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        properties.put("hibernate.hbm2ddl.auto", "update");
        properties.put("hibernate.show_sql", true);
        properties.put("hibernate.format_sql", true);

        // PostgreSQL 特定設定
        properties.put("hibernate.jdbc.lob.non_contextual_creation", true);
        properties.put("hibernate.temp.use_jdbc_metadata_defaults", false);

        return builder
                .dataSource(dataSource)
                .packages("com.example.entity")
                .persistenceUnit("postgresql-ai")
                .properties(properties)
                .build();
    }

    /**
     * PostgreSQL AI 事務管理器
     */
    @Bean(name = "transactionManagerPostgresqlAi")
    public PlatformTransactionManager transactionManagerPostgresqlAi(
            @Qualifier("entityManagerFactoryPostgresqlAi") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}