package io.github.fluentsql.demo.multidb.config;

/**
 * Constants for Transaction Manager Bean Names
 *
 * These constants MUST match the bean names defined in DataSource configuration classes.
 * Used in @Transactional annotations to specify which database transaction to use.
 *
 * Naming Convention: transactionManager{InstanceNameInPascalCase}
 */
public final class TransactionManagerNames {

    /**
     * Transaction manager for PostgreSQL AI instance
     * Bean: @Bean("transactionManagerPostgresqlAi")
     */
    public static final String POSTGRESQL_AI = "transactionManagerPostgresqlAi";

    /**
     * Transaction manager for MySQL Main instance
     * Bean: @Bean("transactionManagerMysqlMain")
     */
    public static final String MYSQL_MAIN = "transactionManagerMysqlMain";

    /**
     * Transaction manager for SQL Server instance
     * Bean: @Bean("transactionManagerMssql")
     */
    public static final String MSSQL = "transactionManagerMssql";

    /**
     * Transaction manager for Oracle instance
     * Bean: @Bean("transactionManagerOracle")
     */
    public static final String ORACLE = "transactionManagerOracle";

    private TransactionManagerNames() {
        // Utility class - prevent instantiation
    }
}
