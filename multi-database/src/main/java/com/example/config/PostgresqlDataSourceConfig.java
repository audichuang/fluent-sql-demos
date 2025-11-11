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
 * PostgreSQL 資料源配置
 */
@Slf4j
@Configuration
@org.springframework.boot.autoconfigure.condition.ConditionalOnProperty(
    name = "fluent.sql.instances.postgresql-main.enabled",
    havingValue = "true",
    matchIfMissing = false
)
@EnableJpaRepositories(
    basePackages = "com.example.repository.postgresqlmain",
    entityManagerFactoryRef = "entityManagerFactoryPostgresqlMain",
    transactionManagerRef = "transactionManagerPostgresqlMain"
)
public class PostgresqlDataSourceConfig {

    /**
     * PostgreSQL 資料源配置
     */
    @Bean(name = "postgresqlMainDataSource")
    public DataSource postgresqlMainDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:postgresql://192.168.31.247:5444/fluent_test_db");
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

        config.setPoolName("PostgreSQL-HikariPool");

        log.info("配置 PostgreSQL 資料源: 192.168.31.105:5444/fluent_sql_test");
        return new HikariDataSource(config);
    }

    /**
     * PostgreSQL EntityManagerFactory
     */
    @Bean(name = "entityManagerFactoryPostgresqlMain")
    public LocalContainerEntityManagerFactoryBean entityManagerFactoryPostgresqlMain(
            EntityManagerFactoryBuilder builder,
            @Qualifier("postgresqlMainDataSource") DataSource dataSource,
            JpaProperties jpaProperties) {

        Map<String, Object> properties = new HashMap<>(jpaProperties.getProperties());
        properties.put("hibernate.dialect", "org.hibernate.dialect.PostgreSQLDialect");
        properties.put("hibernate.hbm2ddl.auto", "update");
        properties.put("hibernate.show_sql", true);
        properties.put("hibernate.format_sql", true);

        return builder
                .dataSource(dataSource)
                .packages("com.example.entity.postgresqlmain")
                .persistenceUnit("postgresql")
                .properties(properties)
                .build();
    }

    /**
     * PostgreSQL 事務管理器
     */
    @Bean(name = "transactionManagerPostgresqlMain")
    public PlatformTransactionManager transactionManagerPostgresqlMain(
            @Qualifier("entityManagerFactoryPostgresqlMain") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}