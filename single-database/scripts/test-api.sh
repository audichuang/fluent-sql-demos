#!/bin/bash

# FluentSQL Single-DB Demo - API Test Script
# This script tests all CRUD operations using FluentSQL

BASE_URL="http://localhost:8081/api"

echo "========================================="
echo "FluentSQL Single-DB Demo API Tests"
echo "========================================="
echo ""

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Test counter
PASS=0
FAIL=0

# Function to print test results
print_result() {
    if [ $1 -eq 0 ]; then
        echo -e "${GREEN}✓ PASS${NC}: $2"
        ((PASS++))
    else
        echo -e "${RED}✗ FAIL${NC}: $2"
        ((FAIL++))
    fi
}

# Function to make API call and check response
test_api() {
    local method=$1
    local endpoint=$2
    local data=$3
    local description=$4

    echo -e "${YELLOW}Testing:${NC} $description"

    if [ -z "$data" ]; then
        response=$(curl -s -X $method "$BASE_URL$endpoint" -H "Content-Type: application/json")
    else
        response=$(curl -s -X $method "$BASE_URL$endpoint" -H "Content-Type: application/json" -d "$data")
    fi

    echo "Response: $response"

    # Check if response contains "success":true
    if echo "$response" | grep -q '"success":true'; then
        print_result 0 "$description"
    else
        print_result 1 "$description"
    fi
    echo ""
}

echo "========================================="
echo "1. USER CRUD OPERATIONS"
echo "========================================="
echo ""

# Create User
test_api "POST" "/users" \
    '{"userName":"John Doe","emailAddress":"john@example.com","ageYears":30,"isActive":true}' \
    "Create User - John Doe"

test_api "POST" "/users" \
    '{"userName":"Jane Smith","emailAddress":"jane@example.com","ageYears":25,"isActive":true}' \
    "Create User - Jane Smith"

test_api "POST" "/users" \
    '{"userName":"Bob Johnson","emailAddress":"bob@example.com","ageYears":35,"isActive":false}' \
    "Create User - Bob Johnson"

# Get All Users
test_api "GET" "/users" "" \
    "Get All Users"

# Search Users - Dynamic SQL with [condition] syntax
test_api "POST" "/users/search" \
    '{"userName":"john"}' \
    "Search Users by Name (ILIKE %john%)"

test_api "POST" "/users/search" \
    '{"isActive":true}' \
    "Search Active Users"

test_api "POST" "/users/search" \
    '{"minAge":30}' \
    "Search Users with Age >= 30"

test_api "POST" "/users/search" \
    '{"userName":"smith","isActive":true,"minAge":20,"maxAge":30}' \
    "Search Users - Multiple Conditions"

echo "========================================="
echo "2. PRODUCT CRUD OPERATIONS"
echo "========================================="
echo ""

# Create Products
test_api "POST" "/products" \
    '{"productName":"Laptop","price":999.99,"stockQuantity":50}' \
    "Create Product - Laptop"

test_api "POST" "/products" \
    '{"productName":"Mouse","price":29.99,"stockQuantity":100}' \
    "Create Product - Mouse"

test_api "POST" "/products" \
    '{"productName":"Keyboard","price":79.99,"stockQuantity":75}' \
    "Create Product - Keyboard"

# Get All Products
test_api "GET" "/products" "" \
    "Get All Products"

echo "========================================="
echo "3. ORDER OPERATIONS (Transaction Test)"
echo "========================================="
echo ""

# Create Order - Success Case
test_api "POST" "/orders" \
    '{"userId":1,"productId":1,"quantity":2}' \
    "Create Order - Success (Reduce Stock + Create Order)"

# Get All Orders
test_api "GET" "/orders" "" \
    "Get All Orders"

# Verify stock reduced
test_api "GET" "/products/1" "" \
    "Verify Product Stock Reduced"

echo ""
echo "========================================="
echo "4. TRANSACTION ROLLBACK TEST"
echo "========================================="
echo ""

# Create Order - Insufficient Stock (Should Fail and Rollback)
test_api "POST" "/orders" \
    '{"userId":1,"productId":2,"quantity":200}' \
    "Create Order - Insufficient Stock (Should Fail)"

# Verify stock NOT reduced
test_api "GET" "/products/2" "" \
    "Verify Product Stock NOT Reduced (Rollback)"

echo ""
echo "========================================="
echo "5. UPDATE AND DELETE OPERATIONS"
echo "========================================="
echo ""

# Update User
test_api "PUT" "/users/1" \
    '{"userName":"John Doe Updated","emailAddress":"john.updated@example.com","ageYears":31,"isActive":true}' \
    "Update User"

# Verify Update
test_api "GET" "/users/1" "" \
    "Verify User Updated"

# Delete User
test_api "DELETE" "/users/3" "" \
    "Delete User"

# Verify Deletion
test_api "GET" "/users" "" \
    "Verify User Deleted (List All Users)"

echo ""
echo "========================================="
echo "TEST SUMMARY"
echo "========================================="
echo -e "${GREEN}Passed: $PASS${NC}"
echo -e "${RED}Failed: $FAIL${NC}"
echo ""

if [ $FAIL -eq 0 ]; then
    echo -e "${GREEN}All tests passed!${NC}"
    exit 0
else
    echo -e "${RED}Some tests failed.${NC}"
    exit 1
fi
