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
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;
import java.util.HashMap;
import java.util.Map;

/**
 * MySQL 資料源配置
 */
@Slf4j
@Configuration
@EnableJpaRepositories(
    basePackages = "com.example.repository.mysqlmain",
    entityManagerFactoryRef = "entityManagerFactoryMysqlMain",
    transactionManagerRef = "transactionManagerMysqlMain"
)
public class MysqlDataSourceConfig {

    /**
     * MySQL 資料源配置
     */
    @Primary
    @Bean(name = "mysqlMainDataSource")
    public DataSource mysqlMainDataSource() {
        HikariConfig config = new HikariConfig();
        config.setJdbcUrl("jdbc:mysql://localhost:3307/test_db?useUnicode=true&characterEncoding=utf8&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Taipei");
        config.setUsername("root");
        config.setPassword("password123");
        config.setDriverClassName("com.mysql.cj.jdbc.Driver");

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

        config.setPoolName("MySQL-HikariPool");

        log.info("配置 MySQL 資料源: localhost:3307");
        return new HikariDataSource(config);
    }

    /**
     * MySQL EntityManagerFactory
     */
    @Primary
    @Bean(name = "entityManagerFactoryMysqlMain")
    public LocalContainerEntityManagerFactoryBean entityManagerFactoryMysqlMain(
            EntityManagerFactoryBuilder builder,
            @Qualifier("mysqlMainDataSource") DataSource dataSource,
            JpaProperties jpaProperties) {

        Map<String, Object> properties = new HashMap<>(jpaProperties.getProperties());
        properties.put("hibernate.dialect", "org.hibernate.dialect.MySQLDialect");
        properties.put("hibernate.hbm2ddl.auto", "update");
        properties.put("hibernate.show_sql", true);
        properties.put("hibernate.format_sql", true);

        return builder
                .dataSource(dataSource)
                .packages("com.example.entity.mysqlmain")
                .persistenceUnit("mysql-main")
                .properties(properties)
                .build();
    }

    /**
     * MySQL 事務管理器
     */
    @Primary
    @Bean(name = "transactionManagerMysqlMain")
    public PlatformTransactionManager transactionManagerMysqlMain(
            @Qualifier("entityManagerFactoryMysqlMain") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}