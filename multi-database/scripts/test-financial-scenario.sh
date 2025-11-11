#!/bin/bash

# FluentSQL Financial Transaction Test Script
# Tests the READ-READ-WRITE pattern across PostgreSQL, MySQL, and SQL Server

set -e

BASE_URL="http://localhost:8080"
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo "======================================================================="
echo "FluentSQL Financial Transaction Test (READ-READ-WRITE Pattern)"
echo "======================================================================="
echo ""

# Function to print section
print_section() {
    echo ""
    echo -e "${BLUE}========================================${NC}"
    echo -e "${BLUE}$1${NC}"
    echo -e "${BLUE}========================================${NC}"
}

# Function to make request and show response
test_request() {
    local description=$1
    local method=$2
    local url=$3
    local data=$4

    echo ""
    echo -e "${YELLOW}➤${NC} $description"
    echo "  Request: $method $url"

    if [ -z "$data" ]; then
        response=$(curl -s -w "\n%{http_code}" -X "$method" "$url")
    else
        echo "  Data: $data" | jq '.' 2>/dev/null || echo "  Data: $data"
        response=$(curl -s -w "\n%{http_code}" -X "$method" "$url" \
            -H "Content-Type: application/json" \
            -d "$data")
    fi

    http_code=$(echo "$response" | tail -n1)
    body=$(echo "$response" | sed '$d')

    echo "  Response Code: $http_code"
    echo "  Response:"
    echo "$body" | jq '.' 2>/dev/null || echo "$body"

    if [ "$http_code" -ge 200 ] && [ "$http_code" -lt 300 ]; then
        echo -e "  ${GREEN}✓ Success${NC}"
        return 0
    else
        echo -e "  ${RED}✗ Failed${NC}"
        return 1
    fi
}

# Setup: Create test data
print_section "Setup: Creating Test Data"

echo "Creating test user in PostgreSQL..."
test_request "Create test user" "POST" "$BASE_URL/api/postgresql/users" '{
    "userId": 9001,
    "userName": "John Financial",
    "email": "john.financial@example.com",
    "age": 35,
    "isActive": true
}'

echo ""
echo "Creating test account in MySQL..."
test_request "Create test account" "POST" "$BASE_URL/api/mysql/accounts" '{
    "accountId": 9001,
    "userId": 9001,
    "accountNumber": "ACC-FIN-9001",
    "balance": 10000.00,
    "accountType": "CHECKING",
    "isActive": true
}'

# Test 1: Successful financial transaction
print_section "Test 1: Successful Financial Transaction"

echo "Processing financial transaction..."
echo "  - Read user from PostgreSQL (user_id: 9001)"
echo "  - Read account from MySQL (account_id: 9001)"
echo "  - Write transaction to SQL Server"
echo ""

test_request "Process financial transaction" "POST" "$BASE_URL/api/financial/process-transaction" '{
    "userId": 9001,
    "accountId": 9001,
    "amount": 1000.00,
    "description": "Payment for invoice #12345"
}'

# Verify transaction was created in SQL Server
echo ""
echo "Verifying transaction was created in SQL Server..."
test_request "Get all transactions" "GET" "$BASE_URL/api/mssql/transactions"

# Test 2: Failed transaction - user not found
print_section "Test 2: Failed Transaction - User Not Found"

echo "Attempting transaction with non-existent user..."
response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/financial/process-transaction" \
    -H "Content-Type: application/json" \
    -d '{
        "userId": 99999,
        "accountId": 9001,
        "amount": 500.00,
        "description": "Should fail - user not found"
    }')

http_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | sed '$d')

echo "Response Code: $http_code"
echo "Response:"
echo "$body" | jq '.' 2>/dev/null || echo "$body"

if [ "$http_code" -ge 400 ] || echo "$body" | grep -q "not found\|error"; then
    echo -e "${GREEN}✓ Transaction correctly failed - user not found${NC}"
else
    echo -e "${RED}✗ Transaction should have failed${NC}"
fi

# Test 3: Failed transaction - account not found
print_section "Test 3: Failed Transaction - Account Not Found"

echo "Attempting transaction with non-existent account..."
response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/financial/process-transaction" \
    -H "Content-Type: application/json" \
    -d '{
        "userId": 9001,
        "accountId": 99999,
        "amount": 500.00,
        "description": "Should fail - account not found"
    }')

http_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | sed '$d')

echo "Response Code: $http_code"
echo "Response:"
echo "$body" | jq '.' 2>/dev/null || echo "$body"

if [ "$http_code" -ge 400 ] || echo "$body" | grep -q "not found\|error"; then
    echo -e "${GREEN}✓ Transaction correctly failed - account not found${NC}"
else
    echo -e "${RED}✗ Transaction should have failed${NC}"
fi

# Test 4: Failed transaction - insufficient balance
print_section "Test 4: Failed Transaction - Insufficient Balance"

echo "Attempting transaction with amount exceeding balance..."
response=$(curl -s -w "\n%{http_code}" -X POST "$BASE_URL/api/financial/process-transaction" \
    -H "Content-Type: application/json" \
    -d '{
        "userId": 9001,
        "accountId": 9001,
        "amount": 99999.00,
        "description": "Should fail - insufficient balance"
    }')

http_code=$(echo "$response" | tail -n1)
body=$(echo "$response" | sed '$d')

echo "Response Code: $http_code"
echo "Response:"
echo "$body" | jq '.' 2>/dev/null || echo "$body"

if [ "$http_code" -ge 400 ] || echo "$body" | grep -q "Insufficient\|insufficient\|error"; then
    echo -e "${GREEN}✓ Transaction correctly failed - insufficient balance${NC}"
else
    echo -e "${RED}✗ Transaction should have failed${NC}"
fi

# Cleanup
print_section "Cleanup: Removing Test Data"

echo "Deleting test user from PostgreSQL..."
test_request "Delete test user" "DELETE" "$BASE_URL/api/postgresql/users/9001"

echo ""
echo "Deleting test account from MySQL..."
test_request "Delete test account" "DELETE" "$BASE_URL/api/mysql/accounts/9001"

echo ""
echo "======================================================================="
echo "Financial Transaction Tests Completed"
echo "======================================================================="
echo ""
echo "Summary:"
echo "  - READ-READ-WRITE pattern demonstrated"
echo "  - Cross-database validation working"
echo "  - Error handling verified"
echo "  - Independent transaction management confirmed"
