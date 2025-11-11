package io.github.fluentsql.demo.multidb;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * FluentSQL Multi-Database Demo Application
 *
 * Demonstrates FluentSQL's capability to manage multiple databases with independent transactions.
 *
 * Key Features:
 * - Connect to 4 databases simultaneously (PostgreSQL, MySQL, SQL Server, Oracle)
 * - Independent transaction management per database
 * - Cross-database queries in single request
 * - Financial industry pattern: READ-READ-WRITE with rollback guarantee
 */
@SpringBootApplication
@EnableTransactionManagement
public class MultiDbDemoApplication {

    public static void main(String[] args) {
        SpringApplication.run(MultiDbDemoApplication.class, args);
    }
}
