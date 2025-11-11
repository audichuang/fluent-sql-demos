package io.github.fluentsql.demo.multidb.config;

import com.zaxxer.hikari.HikariDataSource;
import jakarta.persistence.EntityManagerFactory;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.jdbc.DataSourceProperties;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.orm.jpa.EntityManagerFactoryBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.jpa.repository.config.EnableJpaRepositories;
import org.springframework.orm.jpa.JpaTransactionManager;
import org.springframework.orm.jpa.LocalContainerEntityManagerFactoryBean;
import org.springframework.transaction.PlatformTransactionManager;

import javax.sql.DataSource;

/**
 * SQL Server DataSource Configuration
 *
 * Configures SQL Server database connection with explicit transaction manager.
 */
@Configuration
@EnableJpaRepositories(
    basePackages = "io.github.fluentsql.demo.multidb.repository.mssql",
    entityManagerFactoryRef = "entityManagerFactoryMssql",
    transactionManagerRef = TransactionManagerNames.MSSQL
)
public class MsSqlDataSourceConfig {

    @Bean("mssqlDataSourceProperties")
    @ConfigurationProperties("spring.datasource.mssql")
    public DataSourceProperties mssqlDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean("mssqlDataSource")
    public DataSource mssqlDataSource(
            @Qualifier("mssqlDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    @Bean("entityManagerFactoryMssql")
    public LocalContainerEntityManagerFactoryBean entityManagerFactoryMssql(
            EntityManagerFactoryBuilder builder,
            @Qualifier("mssqlDataSource") DataSource dataSource) {
        return builder
                .dataSource(dataSource)
                .packages("io.github.fluentsql.demo.multidb.domain")
                .persistenceUnit("mssql")
                .build();
    }

    @Bean(TransactionManagerNames.MSSQL)
    public PlatformTransactionManager transactionManagerMssql(
            @Qualifier("entityManagerFactoryMssql") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
