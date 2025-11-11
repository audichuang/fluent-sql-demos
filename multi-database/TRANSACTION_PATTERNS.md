# Transaction Patterns: Correct vs Incorrect

This document shows correct and incorrect patterns for multi-database transaction management in FluentSQL.

## Pattern 1: Single Database WRITE

### ✅ CORRECT - Explicit Transaction Manager

```java
@Service
public class UserService {
    private final FluentSql fluentSql;

    @Transactional("transactionManagerPostgresqlAi")  // ✅ Explicit transaction manager
    public void createUser(User user) {
        fluentSql
            .from("postgresql-ai")
            .nativeSql("INSERT INTO users (...) VALUES (...)")
            .param("name", user.getName())
            .execute();
    }
}
```

**Why This Works:**
- Explicitly specifies which database's transaction manager to use
- Guarantees rollback on exception
- Clear transaction boundary

### ❌ INCORRECT - No Transaction Manager Specified

```java
@Service
public class UserService {
    private final FluentSql fluentSql;

    @Transactional  // ❌ Which database's transaction manager?
    public void createUser(User user) {
        fluentSql
            .from("postgresql-ai")
            .nativeSql("INSERT INTO users (...) VALUES (...)")
            .execute();
    }
}
```

**Why This Fails:**
- In multi-DB setup, Spring doesn't know which transaction manager to use
- May use wrong transaction manager (e.g., MySQL manager for PostgreSQL operation)
- Rollback may not work correctly

---

## Pattern 2: Cross-Database READ Operations

### ✅ CORRECT - No Transaction Needed

```java
@Service
public class ReportService {
    private final FluentSql fluentSql;

    // ✅ No @Transactional needed for reads
    public Report generateReport() {
        long pgCount = fluentSql
            .from("postgresql-ai")
            .nativeSql("SELECT COUNT(*) FROM users")
            .count();

        long mysqlCount = fluentSql
            .from("mysql-main")
            .nativeSql("SELECT COUNT(*) FROM accounts")
            .count();

        return new Report(pgCount, mysqlCount);
    }
}
```

**Why This Works:**
- READ operations don't need transactions
- No transaction overhead
- Each query executes independently

### ⚠️ ACCEPTABLE - Read-Only Transaction (but unnecessary)

```java
@Service
public class ReportService {
    private final FluentSql fluentSql;

    @Transactional(readOnly = true)  // ⚠️ Works but adds overhead
    public Report generateReport() {
        // Same as above
    }
}
```

**Why This Works (but not ideal):**
- Read-only transaction is safe but adds overhead
- In multi-DB, uses default transaction manager (may not be what you want)
- Better to omit `@Transactional` entirely for reads

---

## Pattern 3: Cross-Database WRITE Operations

### ✅ CORRECT - Separate Service Methods with Explicit Transactions

```java
@Service
public class DataSyncService {
    private final PostgreSqlService postgreSqlService;
    private final MySqlService mySqlService;

    // ✅ Coordinator: NO @Transactional
    public void syncData(User user, Account account) {
        postgreSqlService.createUser(user);  // Has its own transaction
        mySqlService.createAccount(account); // Has its own transaction
    }
}

@Service
public class PostgreSqlService {
    @Transactional("transactionManagerPostgresqlAi")  // ✅ Explicit
    public void createUser(User user) { ... }
}

@Service
public class MySqlService {
    @Transactional("transactionManagerMysqlMain")  // ✅ Explicit
    public void createAccount(Account account) { ... }
}
```

**Why This Works:**
- Each WRITE has independent transaction
- Each can rollback independently
- Clear transaction boundaries
- Follows financial industry requirements

### ❌ INCORRECT - Single Transaction for Multiple Databases

```java
@Service
public class DataSyncService {
    private final FluentSql fluentSql;

    @Transactional  // ❌ Only manages ONE transaction manager
    public void syncData(User user, Account account) {
        // This uses one transaction manager (e.g., PostgreSQL)
        fluentSql.from("postgresql-ai")
            .nativeSql("INSERT INTO users ...")
            .execute();

        // This may be in auto-commit! No transaction!
        fluentSql.from("mysql-main")
            .nativeSql("INSERT INTO accounts ...")
            .execute();
    }
}
```

**Why This Fails:**
- `@Transactional` only manages ONE transaction manager (the default/primary)
- Second database operation may execute in auto-commit mode
- No rollback guarantee for second database
- Violates financial industry requirements

---

## Pattern 4: Financial Transaction (READ-READ-WRITE)

### ✅ CORRECT - Coordinator Pattern

```java
@Service
public class FinancialTransactionService {
    private final PostgreSqlService postgreSqlService;
    private final MySqlService mySqlService;
    private final MsSqlService msSqlService;

    // ✅ NO @Transactional on coordinator
    public Transaction processTransaction(Request request) {
        // 1. READ from PostgreSQL - no transaction
        User user = postgreSqlService.getUserById(request.getUserId())
            .orElseThrow();

        // 2. READ from MySQL - no transaction
        Account account = mySqlService.getAccountById(request.getAccountId())
            .orElseThrow();

        // Validate
        if (account.getBalance().compareTo(request.getAmount()) < 0) {
            throw new RuntimeException("Insufficient balance");
        }

        // 3. WRITE to SQL Server - independent transaction
        Transaction txn = buildTransaction(user, account, request);
        msSqlService.createTransaction(txn);  // Has @Transactional

        return txn;
    }
}

@Service
public class MsSqlService {
    @Transactional("transactionManagerMssql")  // ✅ Explicit transaction
    public void createTransaction(Transaction txn) {
        fluentSql.from("mssql")
            .nativeSql("INSERT INTO transactions ...")
            .execute();
    }
}
```

**Why This Works:**
- READ operations don't create transactions (efficient)
- WRITE operation has independent transaction with rollback guarantee
- Clear separation of concerns
- Meets financial industry requirements

### ❌ INCORRECT - Transaction on Coordinator

```java
@Service
public class FinancialTransactionService {
    private final FluentSql fluentSql;

    @Transactional  // ❌ Wrong! Only manages ONE database
    public Transaction processTransaction(Request request) {
        // This READ may be in wrong transaction
        User user = fluentSql.from("postgresql-ai")
            .nativeSql("SELECT * FROM users WHERE id = ?")
            .param("id", request.getUserId())
            .as(User.class)
            .getOne().orElseThrow();

        // This READ may be in wrong transaction
        Account account = fluentSql.from("mysql-main")
            .nativeSql("SELECT * FROM accounts WHERE id = ?")
            .param("id", request.getAccountId())
            .as(Account.class)
            .getOne().orElseThrow();

        // This WRITE may not have proper transaction!
        fluentSql.from("mssql")
            .nativeSql("INSERT INTO transactions ...")
            .execute();  // ⚠️ Rollback may not work!

        return transaction;
    }
}
```

**Why This Fails:**
- Single `@Transactional` tries to manage multiple databases
- Only ONE transaction manager is active
- Other databases may operate in auto-commit mode
- No rollback guarantee for SQL Server write
- **CRITICAL FAILURE** in financial applications

---

## Pattern 5: Rollback Testing

### ✅ CORRECT - Test Rollback with Explicit Transaction

```java
@Test
public void testRollback() {
    Long testId = 9999L;

    // Verify initial state: record doesn't exist
    assertFalse(recordExists(testId));

    // Attempt operation that should rollback
    assertThrows(RuntimeException.class, () -> {
        service.createWithError(testId);  // Has @Transactional
    });

    // Verify rollback: record still doesn't exist
    assertFalse(recordExists(testId));
}

@Service
public class TestService {
    @Transactional("transactionManagerPostgresqlAi")
    public void createWithError(Long id) {
        fluentSql.from("postgresql-ai")
            .nativeSql("INSERT INTO users ...")
            .execute();

        throw new RuntimeException("Trigger rollback");
        // ↑ Transaction rolls back, INSERT is undone
    }
}
```

**Why This Works:**
- Explicit transaction manager ensures proper rollback
- Test verifies data is NOT persisted
- Proves rollback capability

---

## Quick Reference

| Scenario | Pattern | Transaction Manager |
|----------|---------|---------------------|
| Single DB WRITE | `@Transactional("transactionManagerPostgresqlAi")` | ✅ Explicit |
| Single DB READ | No `@Transactional` | ✅ None needed |
| Cross-DB READs | No `@Transactional` | ✅ None needed |
| Cross-DB WRITEs | Separate service methods with explicit `@Transactional` | ✅ Explicit per DB |
| READ-READ-WRITE | Coordinator (no `@Transactional`) + explicit WRITE methods | ✅ Explicit for WRITE only |
| Rollback test | `@Transactional("transactionManager...")` | ✅ Explicit |

## Common Mistakes to Avoid

1. ❌ Using `@Transactional` without transaction manager name in multi-DB apps
2. ❌ Putting `@Transactional` on coordinator methods for cross-DB operations
3. ❌ Assuming default transaction manager works for all databases
4. ❌ Mixing WRITE operations for different databases in same transaction
5. ❌ Not testing rollback capability

## Best Practices

1. ✅ Always specify transaction manager explicitly: `@Transactional("transactionManagerName")`
2. ✅ Use constants for transaction manager names (see `TransactionManagerNames`)
3. ✅ Keep coordinator methods free of `@Transactional`
4. ✅ Separate WRITE operations into dedicated service methods with explicit transactions
5. ✅ Test rollback scenarios for critical operations
6. ✅ Document transaction boundaries in code comments
