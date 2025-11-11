# FluentSQL Single-DB Demo

A complete demo application showcasing FluentSQL's capabilities with a single PostgreSQL database.

## Features Demonstrated

### 1. FluentSQL Core Features
- **Fluent API Pattern**: Natural, readable SQL operations
- **Dynamic SQL with `[condition]` syntax**: Optional WHERE clauses that automatically remove when parameters are null/empty
- **Map to VO Conversion**: Automatic snake_case → camelCase mapping using `@JsonProperty`
- **Transaction Management**: Spring `@Transactional` with proper read/write separation
- **Debug Mode**: ThreadLocal-based debugging with zero performance impact

### 2. Application Features
- Complete CRUD operations for Users, Products, and Orders
- Dynamic user search with multiple optional filters
- Transactional order creation (reduce stock + create order)
- Transaction rollback on insufficient stock
- Global exception handling
- REST API with validation

## Project Structure

```
fluent-sql-demo-single-db/
├── src/main/java/io/github/fluentsql/demo/singledb/
│   ├── SingleDbDemoApplication.java       # Main application
│   ├── config/
│   │   └── DatabaseConfig.java            # Database configuration
│   ├── controller/
│   │   ├── UserController.java            # User REST API
│   │   ├── ProductController.java         # Product REST API
│   │   ├── OrderController.java           # Order REST API
│   │   └── GlobalExceptionHandler.java    # Exception handling
│   ├── service/
│   │   ├── UserService.java               # User business logic
│   │   ├── ProductService.java            # Product business logic
│   │   └── OrderService.java              # Order business logic (transactions)
│   ├── repository/
│   │   ├── UserRepository.java            # User data access
│   │   ├── ProductRepository.java         # Product data access
│   │   └── OrderRepository.java           # Order data access
│   ├── domain/
│   │   ├── User.java                      # User domain model
│   │   ├── Product.java                   # Product domain model
│   │   └── Order.java                     # Order domain model
│   └── dto/
│       ├── CreateUserRequest.java         # User creation DTO
│       ├── UserSearchRequest.java         # User search filters
│       ├── CreateProductRequest.java      # Product creation DTO
│       ├── CreateOrderRequest.java        # Order creation DTO
│       └── ApiResponse.java               # Standard API response
├── src/main/resources/
│   ├── application.yml                    # Application configuration
│   └── sql/                               # SQL files
│       ├── user/
│       │   ├── findAllUsers.sql
│       │   ├── findUserById.sql
│       │   ├── findUsersByFilter.sql      # Dynamic SQL with [condition]
│       │   ├── createUser.sql
│       │   ├── updateUser.sql
│       │   └── deleteUser.sql
│       ├── product/
│       │   ├── findAllProducts.sql
│       │   ├── findProductById.sql
│       │   ├── createProduct.sql
│       │   └── reduceStock.sql            # Atomic stock reduction
│       └── order/
│           ├── findAllOrders.sql
│           ├── findOrderById.sql
│           └── createOrder.sql
└── scripts/
    ├── setup-database.sql                 # Database schema setup
    └── test-api.sh                        # Comprehensive API tests
```

## Prerequisites

- Java 17 (Azul JDK recommended)
- Maven 3.8+
- PostgreSQL database (accessible at 192.168.31.105:5444/fluent_sql_test)

## Setup Instructions

### 1. Database Setup

Connect to PostgreSQL and run the setup script:

```bash
psql -h 192.168.31.105 -p 5444 -U postgres -d fluent_sql_test -f scripts/setup-database.sql
```

This creates:
- `users` table (user_id, user_name, email_address, age_years, is_active)
- `products` table (product_id, product_name, price, stock_quantity)
- `orders` table (order_id, user_id, product_id, quantity, total_amount, order_status)

### 2. Build the Project

```bash
export JAVA_HOME=/Users/audi/Library/Java/JavaVirtualMachines/azul-17.0.16/Contents/Home
mvn clean compile
```

### 3. Run the Application

```bash
mvn spring-boot:run
```

The application starts on `http://localhost:8081`

### 4. Run API Tests

```bash
./scripts/test-api.sh
```

## API Endpoints

### User Operations

#### Create User
```bash
curl -X POST http://localhost:8081/api/users \
  -H "Content-Type: application/json" \
  -d '{"userName":"John Doe","emailAddress":"john@example.com","ageYears":30,"isActive":true}'
```

#### Get All Users
```bash
curl http://localhost:8081/api/users
```

#### Get User by ID
```bash
curl http://localhost:8081/api/users/1
```

#### Search Users (Dynamic SQL)
```bash
# Search by name (ILIKE %john%)
curl -X POST http://localhost:8081/api/users/search \
  -H "Content-Type: application/json" \
  -d '{"userName":"john"}'

# Search active users
curl -X POST http://localhost:8081/api/users/search \
  -H "Content-Type: application/json" \
  -d '{"isActive":true}'

# Search with age range
curl -X POST http://localhost:8081/api/users/search \
  -H "Content-Type: application/json" \
  -d '{"minAge":25,"maxAge":35}'

# Multiple conditions (FluentSQL automatically removes null/empty conditions)
curl -X POST http://localhost:8081/api/users/search \
  -H "Content-Type: application/json" \
  -d '{"userName":"smith","isActive":true,"minAge":20}'
```

#### Update User
```bash
curl -X PUT http://localhost:8081/api/users/1 \
  -H "Content-Type: application/json" \
  -d '{"userName":"John Updated","emailAddress":"john.new@example.com","ageYears":31,"isActive":true}'
```

#### Delete User
```bash
curl -X DELETE http://localhost:8081/api/users/1
```

### Product Operations

#### Create Product
```bash
curl -X POST http://localhost:8081/api/products \
  -H "Content-Type: application/json" \
  -d '{"productName":"Laptop","price":999.99,"stockQuantity":50}'
```

#### Get All Products
```bash
curl http://localhost:8081/api/products
```

#### Get Product by ID
```bash
curl http://localhost:8081/api/products/1
```

### Order Operations (Transaction Demo)

#### Create Order (Success Case)
```bash
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"productId":1,"quantity":2}'
```

This operation demonstrates transaction management:
1. Reads product information
2. Checks stock availability
3. Reduces stock (atomic operation with WHERE condition)
4. Creates order record
5. All within a single transaction - rolls back if any step fails

#### Create Order (Insufficient Stock - Rollback Test)
```bash
curl -X POST http://localhost:8081/api/orders \
  -H "Content-Type: application/json" \
  -d '{"userId":1,"productId":1,"quantity":1000}'
```

Expected response:
```json
{
  "success": false,
  "message": "Insufficient stock. Available: 50, Requested: 1000"
}
```

The transaction rolls back - no stock reduction, no order created.

#### Get All Orders
```bash
curl http://localhost:8081/api/orders
```

## FluentSQL Features Highlighted

### 1. Dynamic SQL with `[condition]` Syntax

**SQL File** (`user/findUsersByFilter.sql`):
```sql
SELECT * FROM users
WHERE 1=1
    [AND user_name ILIKE CONCAT('%', :userName, '%')]
    [AND email_address ILIKE CONCAT('%', :emailAddress, '%')]
    [AND is_active = :isActive]
    [AND age_years >= :minAge]
    [AND age_years <= :maxAge]
ORDER BY user_id DESC
```

**Repository Code**:
```java
public List<User> findByFilter(UserSearchRequest request) {
    return fluentSql
            .sqlFile("user/findUsersByFilter")
            .param("userName", request.getUserName())      // null removes condition
            .param("emailAddress", request.getEmailAddress())  // null removes condition
            .param("isActive", request.getIsActive())
            .param("minAge", request.getMinAge())
            .param("maxAge", request.getMaxAge())
            .debug()  // Enable debug mode to see SQL processing
            .as(User.class)
            .getList();
}
```

When `userName` is `"john"` and others are `null`, FluentSQL generates:
```sql
SELECT * FROM users
WHERE 1=1
    AND user_name ILIKE CONCAT('%', 'john', '%')
ORDER BY user_id DESC
```

### 2. Map to VO Conversion with @JsonProperty

**Domain Model**:
```java
public class User {
    @JsonProperty("user_id")
    private Long userId;

    @JsonProperty("user_name")
    private String userName;

    @JsonProperty("email_address")
    private String emailAddress;
    // ...
}
```

FluentSQL automatically maps:
- `user_id` → `userId`
- `user_name` → `userName`
- `email_address` → `emailAddress`

### 3. Transaction Management

**Service Layer**:
```java
@Service
public class OrderService {

    @Transactional  // Write operation - needs transaction
    public void createOrder(CreateOrderRequest request) {
        // 1. Read product
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(...);

        // 2. Validate stock
        if (product.getStockQuantity() < request.getQuantity()) {
            throw new RuntimeException("Insufficient stock");  // Transaction rolls back
        }

        // 3. Reduce stock atomically
        int updated = productRepository.reduceStock(request.getProductId(), request.getQuantity());
        if (updated == 0) {
            throw new RuntimeException("Failed to reduce stock");  // Transaction rolls back
        }

        // 4. Create order
        orderRepository.create(...);
        // Transaction commits if all steps succeed
    }
}
```

### 4. Debug Mode

Enable debug mode to see SQL processing:
```java
fluentSql
    .sqlFile("user/findUsersByFilter")
    .param("userName", "john")
    .debug()  // Shows: original SQL, processed SQL, parameters, results
    .as(User.class)
    .getList();
```

## Configuration

**application.yml**:
```yaml
fluent:
  sql:
    instances:
      postgresql:
        enabled: true
        type: postgresql
        primary: true
    show-sql: true           # Log SQL statements
    condition-mode: ENHANCED  # Remove null/empty conditions
    sql-path: "sql/"         # SQL files root path
```

## Testing

Run the comprehensive test script:
```bash
./scripts/test-api.sh
```

Tests include:
- User CRUD operations
- Dynamic search with multiple conditions
- Product CRUD operations
- Order creation with transaction
- Transaction rollback on insufficient stock
- Update and delete operations

## Architecture Highlights

### Single-DB Mode
This demo uses FluentSQL in **single-DB mode** - connecting to only ONE database (PostgreSQL).

In single-DB mode, you can use the simplified API:
```java
// No need for .from() in single-DB mode
List<User> users = fluentSql
    .sqlFile("user/findAllUsers")
    .as(User.class)
    .getList();
```

For multi-database applications, see the `fluent-sql-demo-multi-db` project.

### Transaction Best Practices
- Use `@Transactional(readOnly = true)` for all read operations
- Use `@Transactional` for all write operations
- Each write method should have explicit transaction boundary
- Coordinator methods orchestrate multiple operations

### Repository Pattern
- Repository layer handles FluentSQL calls
- Service layer contains business logic and transaction boundaries
- Controller layer handles HTTP requests and validation

## Common Use Cases

### 1. Optional Search Filters
Use `[condition]` syntax for optional WHERE clauses - no need for complex query builders.

### 2. Atomic Stock Updates
Use WHERE conditions for optimistic locking:
```sql
UPDATE products
SET stock_quantity = stock_quantity - :quantity
WHERE product_id = :productId
  AND stock_quantity >= :quantity  -- Atomic check
```

### 3. Complex Queries
Store SQL in files for maintainability, version control, and team collaboration.

### 4. Transaction Management
Use Spring's `@Transactional` with clear read/write separation.

## Troubleshooting

### Connection Issues
Verify PostgreSQL is accessible:
```bash
psql -h 192.168.31.105 -p 5444 -U postgres -d fluent_sql_test
```

### Build Issues
Ensure correct JAVA_HOME:
```bash
export JAVA_HOME=/Users/audi/Library/Java/JavaVirtualMachines/azul-17.0.16/Contents/Home
java -version  # Should show Java 17
```

### SQL Not Found
Ensure SQL files are in `src/main/resources/sql/` and paths match:
```java
fluentSql.sqlFile("user/findAllUsers")  // Looks for: sql/user/findAllUsers.sql
```

## Next Steps

1. Run the application and test all endpoints
2. Check debug logs to see SQL processing
3. Modify SQL files and see changes immediately (no recompilation needed)
4. Add new entities following the same pattern
5. Explore multi-database capabilities with `fluent-sql-demo-multi-db`

## Related Projects

- **fluent-sql-core**: The FluentSQL library (this project uses it)
- **fluent-sql-demo-multi-db**: Multi-database demo with PostgreSQL, MySQL, SQL Server
- **fluent-sql-simple**: Simple demo with local dependency
- **fluent-sql-simple-maven**: Simple demo with Maven Central dependency

## License

This demo project is provided as-is for educational purposes.

## Support

For questions or issues with FluentSQL:
- GitHub: https://github.com/audichuang/fluent-sql
- Maven Central: io.github.audichuang:fluent-sql-core
