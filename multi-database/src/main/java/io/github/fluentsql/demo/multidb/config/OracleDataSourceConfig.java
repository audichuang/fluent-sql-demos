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
 * Oracle DataSource Configuration
 *
 * Configures Oracle database connection with explicit transaction manager.
 */
@Configuration
@EnableJpaRepositories(
    basePackages = "io.github.fluentsql.demo.multidb.repository.oracle",
    entityManagerFactoryRef = "entityManagerFactoryOracle",
    transactionManagerRef = TransactionManagerNames.ORACLE
)
public class OracleDataSourceConfig {

    @Bean("oracleDataSourceProperties")
    @ConfigurationProperties("spring.datasource.oracle")
    public DataSourceProperties oracleDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean("oracleDataSource")
    public DataSource oracleDataSource(
            @Qualifier("oracleDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    @Bean("entityManagerFactoryOracle")
    public LocalContainerEntityManagerFactoryBean entityManagerFactoryOracle(
            EntityManagerFactoryBuilder builder,
            @Qualifier("oracleDataSource") DataSource dataSource) {
        return builder
                .dataSource(dataSource)
                .packages("io.github.fluentsql.demo.multidb.domain")
                .persistenceUnit("oracle")
                .build();
    }

    @Bean(TransactionManagerNames.ORACLE)
    public PlatformTransactionManager transactionManagerOracle(
            @Qualifier("entityManagerFactoryOracle") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
