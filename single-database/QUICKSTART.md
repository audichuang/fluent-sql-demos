# Quick Start Guide - FluentSQL Single-DB Demo

## 5-Minute Setup

### 1. Setup Database (1 minute)
```bash
psql -h 192.168.31.105 -p 5444 -U postgres -d fluent_sql_test -f scripts/setup-database.sql
```

### 2. Build and Run (2 minutes)
```bash
export JAVA_HOME=/Users/audi/Library/Java/JavaVirtualMachines/azul-17.0.16/Contents/Home
mvn clean compile
mvn spring-boot:run
```

### 3. Test the API (2 minutes)
```bash
# In a new terminal
./scripts/test-api.sh
```

## Quick API Examples

### Create a User
```bash
curl -X POST http://localhost:8081/api/users \
  -H "Content-Type: application/json" \
  -d '{"userName":"John Doe","emailAddress":"john@example.com","ageYears":30,"isActive":true}'
```

### Search Users (Dynamic SQL)
```bash
# Search by name - shows FluentSQL's [condition] syntax in action
curl -X POST http://localhost:8081/api/users/search \
  -H "Content-Type: application/json" \
  -d '{"userName":"john"}'
```

### Create Product
```bash
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -d '{"productName":"Laptop","price":999.99,"stockQuantity":50}'
```

### Create Order (Transaction Demo)
```bash
# Success case - reduces stock and creates order
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"productId":1,"quantity":2}'

# Failure case - transaction rollback
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"productId":1,"quantity":1000}'
```

## Key FluentSQL Features Demonstrated

### 1. Dynamic SQL with [condition] Syntax
```sql
-- File: sql/user/findUsersByFilter.sql
SELECT * FROM users
WHERE 1=1
    [AND user_name ILIKE CONCAT('%', :userName, '%')]
    [AND is_active = :isActive]
    [AND age_years >= :minAge]
```

When parameters are null/empty, FluentSQL automatically removes those conditions!

### 2. Fluent API
```java
List<User> users = fluentSql
    .sqlFile("user/findUsersByFilter")
    .param("userName", "john")
    .param("isActive", true)
    .debug()  // See SQL processing
    .as(User.class)
    .getList();
```

### 3. Automatic Map to VO Conversion
```java
public class User {
    @JsonProperty("user_id")    // Database: user_id
    private Long userId;          // Java: userId

    @JsonProperty("user_name")   // Database: user_name
    private String userName;      // Java: userName
}
```

No manual mapping needed!

### 4. Transaction Management
```java
@Transactional  // Spring's standard annotation
public void createOrder(CreateOrderRequest request) {
    // 1. Check stock
    // 2. Reduce stock
    // 3. Create order
    // All in one transaction - automatic rollback on error
}
```

## Project Structure (Key Files)

```
src/main/
├── java/.../
│   ├── SingleDbDemoApplication.java  # Main entry point
│   ├── controller/
│   │   ├── UserController.java       # REST endpoints
│   │   └── OrderController.java      # Transaction demo
│   ├── service/
│   │   └── OrderService.java         # Business logic + @Transactional
│   └── repository/
│       └── UserRepository.java       # FluentSQL calls
└── resources/
    ├── application.yml               # Configuration
    └── sql/
        └── user/
            └── findUsersByFilter.sql # Dynamic SQL example
```

## What's Next?

1. **Explore Dynamic SQL**: Modify `sql/user/findUsersByFilter.sql` and test different search combinations
2. **Check Debug Logs**: Look for FluentSQL debug output showing SQL processing
3. **Test Transactions**: Try creating orders with insufficient stock to see rollback
4. **Add Your Own Entity**: Follow the User/Product/Order pattern

## Troubleshooting

**Database Connection Failed**
```bash
# Test PostgreSQL connection
psql -h 192.168.31.105 -p 5444 -U postgres -d fluent_sql_test
```

**Java Version Issue**
```bash
# Verify Java 17
java -version
echo $JAVA_HOME
```

**SQL File Not Found**
- Ensure files are in `src/main/resources/sql/`
- Reference path: `fluentSql.sqlFile("user/findAllUsers")` → `sql/user/findAllUsers.sql`

## Full Documentation

See [README.md](README.md) for complete documentation including:
- Detailed architecture explanation
- All API endpoints
- FluentSQL configuration options
- Advanced transaction patterns
- Troubleshooting guide

## Related Demos

- **fluent-sql-demo-multi-db**: Multi-database demo (PostgreSQL + MySQL + SQL Server)
- **fluent-sql-simple**: Minimal demo with local dependency
- **fluent-sql-simple-maven**: Minimal demo with Maven Central dependency
