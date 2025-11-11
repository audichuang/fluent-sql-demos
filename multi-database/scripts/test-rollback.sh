#!/bin/bash

# FluentSQL Transaction Rollback Test Script
# Tests rollback capability for all databases

echo "======================================================================="
echo "FluentSQL Transaction Rollback Tests"
echo "======================================================================="
echo ""
echo "This script will run integration tests that verify rollback capability"
echo "for PostgreSQL, MySQL, and SQL Server databases."
echo ""
echo "The tests verify that when a transaction fails:"
echo "  - INSERT operations are rolled back (data not persisted)"
echo "  - UPDATE operations are rolled back (original data restored)"
echo "  - DELETE operations are rolled back (data not deleted)"
echo ""

# Set JAVA_HOME
export JAVA_HOME=/Users/audi/Library/Java/JavaVirtualMachines/azul-17.0.16/Contents/Home

# Run rollback tests
echo "Running rollback tests..."
echo ""

mvn test -Dtest="TransactionRollbackIT" -q

exit_code=$?

echo ""
if [ $exit_code -eq 0 ]; then
    echo "======================================================================="
    echo "✓ All rollback tests passed"
    echo "======================================================================="
    echo ""
    echo "Verified:"
    echo "  ✓ PostgreSQL rollback capability"
    echo "  ✓ MySQL rollback capability"
    echo "  ✓ SQL Server rollback capability"
    echo "  ✓ Independent transaction management"
else
    echo "======================================================================="
    echo "✗ Some rollback tests failed"
    echo "======================================================================="
    echo ""
    echo "Please check the test output above for details."
fi

exit $exit_code
