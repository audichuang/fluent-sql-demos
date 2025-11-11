# Multi-Database Transaction Architecture

## Overview

FluentSQL supports independent transaction management for each database, which is **critical for financial industry applications** that require guaranteed rollback capability per database.

## Core Principles

### 1. Independent Transaction Boundaries

Each database maintains its own transaction boundary through explicit transaction manager configuration:

```java
// PostgreSQL transaction manager
@Bean("transactionManagerPostgresqlAi")
public PlatformTransactionManager transactionManagerPostgresqlAi(...) {
    return new JpaTransactionManager(entityManagerFactory);
}

// MySQL transaction manager
@Bean("transactionManagerMysqlMain")
public PlatformTransactionManager transactionManagerMysqlMain(...) {
    return new JpaTransactionManager(entityManagerFactory);
}

// SQL Server transaction manager
@Bean("transactionManagerMssql")
public PlatformTransactionManager transactionManagerMssql(...) {
    return new JpaTransactionManager(entityManagerFactory);
}
```

### 2. Explicit Transaction Manager Specification

Every WRITE operation MUST specify its transaction manager explicitly:

```java
@Service
public class PostgreSqlService {

    // ✅ CORRECT - Explicit transaction manager for WRITE
    @Transactional("transactionManagerPostgresqlAi")
    public void createUser(User user) {
        fluentSql.from("postgresql-ai")
            .nativeSql("INSERT INTO users ...")
            .execute();
    }

    // ✅ CORRECT - READ operations don't need transactions
    public List<User> getAllUsers() {
        return fluentSql.from("postgresql-ai")
            .nativeSql("SELECT * FROM users")
            .as(User.class)
            .getList();
    }
}
```

### 3. Coordinator Pattern (NO @Transactional)

For cross-database operations, the coordinator method should NOT have `@Transactional`:

```java
@Service
public class FinancialTransactionService {

    // ✅ CORRECT - NO @Transactional on coordinator
    public Transaction processFinancialTransaction(Request request) {
        // 1. READ from PostgreSQL (no transaction)
        User user = postgreSqlService.getUserById(userId);

        // 2. READ from MySQL (no transaction)
        Account account = mySqlService.getAccountById(accountId);

        // 3. WRITE to SQL Server (independent transaction with rollback)
        msSqlService.createTransaction(transaction);

        return transaction;
    }
}
```

## Financial Industry Pattern: READ-READ-WRITE

### Scenario
A typical financial application needs to:
1. Read user information from one database
2. Read account information from another database
3. Write transaction record to a third database

### Requirements
- Each WRITE operation must be independently rollbackable
- READ operations should not create unnecessary transactions
- Transaction boundaries must be clear and explicit

### Implementation

```java
@Service
@RequiredArgsConstructor
public class FinancialTransactionService {

    private final PostgreSqlService postgreSqlService;
    private final MySqlService mySqlService;
    private final MsSqlService msSqlService;

    /**
     * NO @Transactional - allows independent transactions per database
     */
    public Transaction processFinancialTransaction(Request request) {
        // Step 1: READ from PostgreSQL - no transaction
        User user = postgreSqlService.getUserById(request.getUserId())
            .orElseThrow(() -> new RuntimeException("User not found"));

        // Step 2: READ from MySQL - no transaction
        Account account = mySqlService.getAccountById(request.getAccountId())
            .orElseThrow(() -> new RuntimeException("Account not found"));

        // Validation
        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        // Step 3: WRITE to SQL Server - independent transaction
        Transaction transaction = buildTransaction(user, account, request);
        msSqlService.createTransaction(transaction); // Has @Transactional

        return transaction;
    }
}

@Service
public class MsSqlService {

    /**
     * WRITE operation with explicit transaction manager
     * Guarantees rollback capability
     */
    @Transactional("transactionManagerMssql")
    public void createTransaction(Transaction transaction) {
        fluentSql.from("mssql")
            .nativeSql("INSERT INTO transactions ...")
            .execute();
    }
}
```

## Transaction Manager Naming Convention

FluentSQL uses a consistent naming pattern for transaction manager beans:

```
transactionManager{InstanceNameInPascalCase}
```

Examples:
- Instance: `postgresql-ai` → Bean: `transactionManagerPostgresqlAi`
- Instance: `mysql-main` → Bean: `transactionManagerMysqlMain`
- Instance: `mssql` → Bean: `transactionManagerMssql`
- Instance: `oracle` → Bean: `transactionManagerOracle`

This naming is defined in `TransactionManagerNames` constants class for type-safe usage:

```java
@Transactional(TransactionManagerNames.POSTGRESQL_AI)
public void createUser(User user) { ... }
```

## Rollback Guarantee

### How Rollback Works

When a WRITE operation fails within a `@Transactional` method:

```java
@Transactional("transactionManagerMssql")
public void createTransaction(Transaction transaction) {
    fluentSql.from("mssql")
        .nativeSql("INSERT INTO transactions ...")
        .execute();

    // If any exception occurs here, the entire transaction rolls back
    if (someValidationFails) {
        throw new RuntimeException("Validation failed");
        // ↑ This triggers automatic rollback
    }
}
```

### Testing Rollback

The demo includes rollback tests that verify:
- INSERT rollback: Data is not persisted when transaction fails
- UPDATE rollback: Original data is restored
- DELETE rollback: Data is not deleted

See `TransactionRollbackIT.java` for comprehensive rollback tests.

## Multi-Database Transaction Flow

```
┌─────────────────────────────────────────────────────────────┐
│ FinancialTransactionService.processFinancialTransaction()  │
│ (NO @Transactional)                                         │
└───────┬─────────────────────┬─────────────────────┬─────────┘
        │                     │                     │
        ▼                     ▼                     ▼
┌───────────────┐    ┌───────────────┐    ┌───────────────┐
│ PostgreSQL    │    │ MySQL         │    │ SQL Server    │
│ READ User     │    │ READ Account  │    │ WRITE Trans   │
│ (no txn)      │    │ (no txn)      │    │ (@Txn)        │
└───────────────┘    └───────────────┘    └───────┬───────┘
                                                   │
                                                   ▼
                                        ┌──────────────────┐
                                        │ Independent      │
                                        │ Transaction      │
                                        │ - Can rollback   │
                                        │ - Isolated       │
                                        └──────────────────┘
```

## Configuration Validation

FluentSQL performs startup validation to ensure:
1. Each enabled datasource has a corresponding `EntityManagerFactory` bean
2. Each database type has at most one primary instance
3. All primary instances are enabled

This fail-fast approach catches configuration errors early.

## Best Practices

### ✅ DO
- Use explicit transaction manager names in `@Transactional`
- Keep coordinator methods free of `@Transactional`
- Separate WRITE operations into dedicated service methods
- Use constants for transaction manager names
- Test rollback scenarios

### ❌ DON'T
- Don't use `@Transactional` without specifying transaction manager in multi-DB apps
- Don't put `@Transactional` on coordinator methods
- Don't assume default transaction manager works for all databases
- Don't mix WRITE operations for different databases in same transaction

## See Also

- [TRANSACTION_PATTERNS.md](./TRANSACTION_PATTERNS.md) - Correct vs incorrect patterns
- [README.md](./README.md) - Setup and usage guide
