# FluentSQL Multi-Database Demo

A comprehensive demonstration of FluentSQL's multi-database capabilities with independent transaction management, specifically designed for financial industry requirements.

## Overview

This demo application showcases FluentSQL's ability to:
- Connect to **4 databases simultaneously** (PostgreSQL, MySQL, SQL Server, Oracle)
- Maintain **independent transaction boundaries** per database
- Execute **cross-database queries** in a single request
- Implement the **READ-READ-WRITE pattern** critical for financial applications
- Guarantee **rollback capability** for write operations

## Project Structure

```
fluent-sql-demo-multi-db/
├── src/main/java/io/github/fluentsql/demo/multidb/
│   ├── config/                    # Database configurations with explicit transaction managers
│   ├── controller/                # REST API controllers
│   ├── service/                   # Business logic with transaction management
│   ├── domain/                    # Domain models
│   └── dto/                       # Data transfer objects
├── src/main/resources/
│   ├── application.yml            # Multi-database configuration
│   └── sql/                       # SQL files organized by database type
└── scripts/                       # CURL test scripts
```

## Prerequisites

### Required Software
- Java 17 (Azul JDK recommended)
- Maven 3.6+
- Docker (for running test databases)

### Database Setup

#### PostgreSQL
```bash
docker run -d --name postgres-demo \
  -e POSTGRES_PASSWORD=postgres \
  -p 5444:5432 \
  postgres:15

# Create test table
docker exec -i postgres-demo psql -U postgres <<EOF
CREATE TABLE test_users (
    user_id BIGINT PRIMARY KEY,
    user_name VARCHAR(100) NOT NULL,
    email VARCHAR(255) NOT NULL,
    age INTEGER,
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

INSERT INTO test_users (user_id, user_name, email, age, is_active)
VALUES (1, 'John Doe', 'john@example.com', 30, true);
EOF
```

#### MySQL
```bash
docker run -d --name mysql-demo \
  -e MYSQL_ROOT_PASSWORD=root \
  -e MYSQL_DATABASE=test_db \
  -p 3307:3306 \
  mysql:8

# Create test table
docker exec -i mysql-demo mysql -uroot -proot test_db <<EOF
CREATE TABLE accounts (
    account_id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    account_number VARCHAR(50) NOT NULL,
    balance DECIMAL(15, 2) DEFAULT 0.00,
    account_type VARCHAR(20) DEFAULT 'CHECKING',
    is_active BOOLEAN DEFAULT true,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

INSERT INTO accounts (account_id, user_id, account_number, balance, account_type)
VALUES (1, 1, 'ACC001', 10000.00, 'CHECKING');
EOF
```

#### SQL Server
```bash
docker run -d --name mssql-demo \
  -e 'ACCEPT_EULA=Y' \
  -e 'SA_PASSWORD=Aa123456' \
  -p 1433:1433 \
  mcr.microsoft.com/mssql/server:2022-latest

# Wait for SQL Server to start
sleep 30

# Create test table
docker exec -i mssql-demo /opt/mssql-tools/bin/sqlcmd -S localhost -U sa -P Aa123456 <<EOF
CREATE DATABASE test_db;
GO
USE test_db;
GO
CREATE TABLE transactions (
    transaction_id BIGINT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    account_id BIGINT NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    status VARCHAR(20) DEFAULT 'PENDING',
    description VARCHAR(500),
    created_at DATETIME DEFAULT GETDATE()
);
GO
EOF
```

## Build and Run

### 1. Build the project
```bash
export JAVA_HOME=/Users/audi/Library/Java/JavaVirtualMachines/azul-17.0.16/Contents/Home
mvn clean package
```

### 2. Run the application
```bash
mvn spring-boot:run
```

The application will start on port 8080.

## API Endpoints

### Health Check
```bash
# Check all database connections
curl http://localhost:8080/api/health
```

### PostgreSQL Operations (Users)
```bash
# Get all users
curl http://localhost:8080/api/postgresql/users

# Get user by ID
curl http://localhost:8080/api/postgresql/users/1

# Create user
curl -X POST http://localhost:8080/api/postgresql/users \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 2,
    "userName": "Jane Smith",
    "email": "jane@example.com",
    "age": 25,
    "isActive": true
  }'

# Update user
curl -X PUT http://localhost:8080/api/postgresql/users/2 \
  -H "Content-Type: application/json" \
  -d '{
    "userName": "Jane Doe",
    "email": "jane.doe@example.com",
    "age": 26,
    "isActive": true
  }'

# Delete user
curl -X DELETE http://localhost:8080/api/postgresql/users/2
```

### MySQL Operations (Accounts)
```bash
# Get all accounts
curl http://localhost:8080/api/mysql/accounts

# Create account
curl -X POST http://localhost:8080/api/mysql/accounts \
  -H "Content-Type: application/json" \
  -d '{
    "accountId": 2,
    "userId": 1,
    "accountNumber": "ACC002",
    "balance": 5000.00,
    "accountType": "SAVINGS",
    "isActive": true
  }'
```

### SQL Server Operations (Transactions)
```bash
# Get all transactions
curl http://localhost:8080/api/mssql/transactions
```

### Financial Transaction (READ-READ-WRITE Pattern)
```bash
# Process financial transaction
curl -X POST http://localhost:8080/api/financial/process-transaction \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "accountId": 1,
    "amount": 1000.00,
    "description": "Payment for invoice #12345"
  }'
```

## Test Scripts

Run comprehensive tests with the provided scripts:

```bash
# Test all database CRUD operations
./scripts/test-all-databases.sh

# Test financial scenario (READ-READ-WRITE)
./scripts/test-financial-scenario.sh

# Test rollback capability
./scripts/test-rollback.sh
```

## Rollback Testing

This demo includes **48 comprehensive rollback tests** (12 per database) verifying transaction rollback capability:

```bash
# Run all rollback tests (PostgreSQL, MySQL, SQL Server, Oracle)
export JAVA_HOME=/Users/audi/Library/Java/JavaVirtualMachines/azul-17.0.16/Contents/Home
mvn test -Dtest="*RollbackIT" -q

# Run tests for specific database
mvn test -Dtest="PostgresqlRollbackIT" -q  # 12 PostgreSQL tests
mvn test -Dtest="MysqlRollbackIT" -q       # 12 MySQL tests
mvn test -Dtest="MssqlRollbackIT" -q       # 12 SQL Server tests
mvn test -Dtest="OracleRollbackIT" -q      # 12 Oracle tests
```

Each database has 12 tests covering:
1. INSERT rollback
2. UPDATE rollback
3. DELETE rollback
4. Bulk INSERT rollback (100 records)
5. Nested transaction rollback (REQUIRES_NEW)
6. Concurrent rollback (10 threads)
7. Multiple operations in single transaction
8. Update multiple fields rollback
9. Rollback isolation test
10. Large dataset rollback (500 records)
11. Database-specific features rollback
12. Consecutive rollbacks (5 times)

See [ROLLBACK_VERIFICATION.md](./ROLLBACK_VERIFICATION.md) for detailed rollback testing documentation.

## Key Features Demonstrated

### 1. Independent Transaction Management
Each database has its own transaction manager with explicit naming:
- `transactionManagerPostgresqlAi`
- `transactionManagerMysqlMain`
- `transactionManagerMssql`
- `transactionManagerOracle`

### 2. Financial Industry Pattern
The `FinancialTransactionService` demonstrates:
- Coordinator method with NO `@Transactional` annotation
- Independent transactions for each database
- Rollback guarantee for write operations
- Cross-database data validation

### 3. FluentSQL API Usage
```java
// Switch between databases seamlessly
fluentSql.from("postgresql-ai").nativeSql("...").execute();
fluentSql.from("mysql-main").nativeSql("...").execute();
fluentSql.from("mssql").nativeSql("...").execute();
```

## Architecture Highlights

See [ARCHITECTURE.md](./ARCHITECTURE.md) for detailed architecture documentation.

See [TRANSACTION_PATTERNS.md](./TRANSACTION_PATTERNS.md) for correct vs incorrect transaction patterns.

## Troubleshooting

### Database connection issues
- Ensure all Docker containers are running
- Verify port mappings (PostgreSQL: 5444, MySQL: 3307, SQL Server: 1433)
- Check credentials in `application.yml`

### Transaction rollback not working
- Verify explicit transaction manager is specified in `@Transactional` annotation
- Ensure coordinator method does NOT have `@Transactional`
- Check logs for transaction boundaries

## License

MIT License
