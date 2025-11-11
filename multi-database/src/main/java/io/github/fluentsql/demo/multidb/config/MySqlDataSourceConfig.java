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
 * MySQL DataSource Configuration
 *
 * Configures MySQL database connection with explicit transaction manager.
 */
@Configuration
@EnableJpaRepositories(
    basePackages = "io.github.fluentsql.demo.multidb.repository.mysql",
    entityManagerFactoryRef = "entityManagerFactoryMysqlMain",
    transactionManagerRef = TransactionManagerNames.MYSQL_MAIN
)
public class MySqlDataSourceConfig {

    @Bean("mysqlMainDataSourceProperties")
    @ConfigurationProperties("spring.datasource.mysql-main")
    public DataSourceProperties mysqlMainDataSourceProperties() {
        return new DataSourceProperties();
    }

    @Bean("mysqlMainDataSource")
    public DataSource mysqlMainDataSource(
            @Qualifier("mysqlMainDataSourceProperties") DataSourceProperties properties) {
        return properties.initializeDataSourceBuilder()
                .type(HikariDataSource.class)
                .build();
    }

    @Bean("entityManagerFactoryMysqlMain")
    public LocalContainerEntityManagerFactoryBean entityManagerFactoryMysqlMain(
            EntityManagerFactoryBuilder builder,
            @Qualifier("mysqlMainDataSource") DataSource dataSource) {
        return builder
                .dataSource(dataSource)
                .packages("io.github.fluentsql.demo.multidb.domain")
                .persistenceUnit("mysql-main")
                .build();
    }

    @Bean(TransactionManagerNames.MYSQL_MAIN)
    public PlatformTransactionManager transactionManagerMysqlMain(
            @Qualifier("entityManagerFactoryMysqlMain") EntityManagerFactory entityManagerFactory) {
        return new JpaTransactionManager(entityManagerFactory);
    }
}
