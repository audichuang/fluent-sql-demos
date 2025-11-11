#!/bin/bash

# FluentSQL Multi-Database CRUD Test Script
# Tests CRUD operations on PostgreSQL, MySQL, and SQL Server

set -e

BASE_URL="http://localhost:8080"
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

echo "========================================"
echo "FluentSQL Multi-Database CRUD Test"
echo "========================================"
echo ""

# Function to print test result
print_result() {
    local test_name=$1
    local status=$2
    if [ "$status" -eq 0 ]; then
        echo -e "${GREEN}✓${NC} $test_name"
    else
        echo -e "${RED}✗${NC} $test_name"
    fi
}

# Function to make request and check response
test_request() {
    local description=$1
    local method=$2
    local url=$3
    local data=$4

    echo ""
    echo -e "${YELLOW}Testing:${NC} $description"
    echo "Request: $method $url"

    if [ -z "$data" ]; then
        response=$(curl -s -w "\n%{http_code}" -X "$method" "$url")
    else
        response=$(curl -s -w "\n%{http_code}" -X "$method" "$url" \
            -H "Content-Type: application/json" \
            -d "$data")
    fi

    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')

    echo "Response Code: $http_code"
    echo "Response Body: $body" | jq '.' 2>/dev/null || echo "$body"

    if [ "$http_code" -ge 200 ] && [ "$http_code" -lt 300 ]; then
        print_result "$description" 0
        return 0
    else
        print_result "$description" 1
        return 1
    fi
}

# Health Check
echo "========================================"
echo "1. Health Check"
echo "========================================"
test_request "Health check all databases" "GET" "$BASE_URL/api/health"

# PostgreSQL CRUD
echo ""
echo "========================================"
echo "2. PostgreSQL CRUD Operations"
echo "========================================"

test_request "Get all users (PostgreSQL)" "GET" "$BASE_URL/api/postgresql/users"

test_request "Create user (PostgreSQL)" "POST" "$BASE_URL/api/postgresql/users" '{
    "userId": 2001,
    "userName": "Test User PostgreSQL",
    "email": "test.pg@example.com",
    "age": 30,
    "isActive": true
}'

test_request "Get user by ID (PostgreSQL)" "GET" "$BASE_URL/api/postgresql/users/2001"

test_request "Update user (PostgreSQL)" "PUT" "$BASE_URL/api/postgresql/users/2001" '{
    "userName": "Updated User PostgreSQL",
    "email": "updated.pg@example.com",
    "age": 31,
    "isActive": true
}'

test_request "Delete user (PostgreSQL)" "DELETE" "$BASE_URL/api/postgresql/users/2001"

# MySQL CRUD
echo ""
echo "========================================"
echo "3. MySQL CRUD Operations"
echo "========================================"

test_request "Get all accounts (MySQL)" "GET" "$BASE_URL/api/mysql/accounts"

test_request "Create account (MySQL)" "POST" "$BASE_URL/api/mysql/accounts" '{
    "accountId": 2001,
    "userId": 1,
    "accountNumber": "ACC-TEST-2001",
    "balance": 5000.00,
    "accountType": "SAVINGS",
    "isActive": true
}'

test_request "Get account by ID (MySQL)" "GET" "$BASE_URL/api/mysql/accounts/2001"

test_request "Update account (MySQL)" "PUT" "$BASE_URL/api/mysql/accounts/2001" '{
    "accountNumber": "ACC-UPDATED-2001",
    "balance": 6000.00,
    "accountType": "CHECKING",
    "isActive": true
}'

test_request "Delete account (MySQL)" "DELETE" "$BASE_URL/api/mysql/accounts/2001"

# SQL Server CRUD
echo ""
echo "========================================"
echo "4. SQL Server CRUD Operations"
echo "========================================"

test_request "Get all transactions (MSSQL)" "GET" "$BASE_URL/api/mssql/transactions"

# Note: Transactions are typically created via financial transaction endpoint
# Direct creation for testing purposes
test_request "Create transaction (MSSQL)" "POST" "$BASE_URL/api/mssql/transactions" '{
    "transactionId": 2001,
    "userId": 1,
    "accountId": 1,
    "amount": 100.00,
    "transactionType": "DEBIT",
    "status": "COMPLETED",
    "description": "Test transaction"
}'

test_request "Get transaction by ID (MSSQL)" "GET" "$BASE_URL/api/mssql/transactions/2001"

test_request "Update transaction (MSSQL)" "PUT" "$BASE_URL/api/mssql/transactions/2001" '{
    "status": "VERIFIED",
    "description": "Updated test transaction"
}'

test_request "Delete transaction (MSSQL)" "DELETE" "$BASE_URL/api/mssql/transactions/2001"

echo ""
echo "========================================"
echo "All Tests Completed"
echo "========================================"
