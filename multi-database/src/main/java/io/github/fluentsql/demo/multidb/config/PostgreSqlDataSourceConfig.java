package io.github.fluentsql.demo.multidb.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * PostgreSQL DataSource Configuration
 *
 * Configures PostgreSQL database connection with explicit transaction manager.
 * This is the PRIMARY datasource for the application.
 */
@Configuration
@EnableJpaRepositories(
    basePackages = "io.github.fluentsql.demo.multidb.repository.postgresql",
    entityManagerFactoryRef = "entityManagerFactoryPostgresqlAi",
    transactionManagerRef = TransactionManagerNames.POSTGRESQL_AI
)
public class PostgreSqlDataSourceConfig {

    @Primary
    @Bean("postgresqlAiDataSourceProperties")
    @ConfigurationProperties("spring.datasource.postgresql-ai")
    public DataSourceProperties postgresqlAiDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Primary
    @Bean("postgresqlAiDataSource")
    public DataSource postgresqlAiDataSource(
            @Qualifier("postgresqlAiDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    @Primary
    @Bean("entityManagerFactoryPostgresqlAi")
    public LocalContainerEntityManagerFactoryBean entityManagerFactoryPostgresqlAi(
            EntityManagerFactoryBuilder builder,
            @Qualifier("postgresqlAiDataSource") DataSource dataSource) {
        return builder
                .dataSource(dataSource)
                .packages("io.github.fluentsql.demo.multidb.domain")
                .persistenceUnit("postgresql-ai")
                .build();
    }

    @Primary
    @Bean(TransactionManagerNames.POSTGRESQL_AI)
    public PlatformTransactionManager transactionManagerPostgresqlAi(
            @Qualifier("entityManagerFactoryPostgresqlAi") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
