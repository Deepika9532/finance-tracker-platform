#!/bin/bash

# run_tests.sh
# Script to run all tests for the Finance Tracker Mobile App

echo "Running all tests for Finance Tracker Mobile App..."

# Navigate to the project root
cd "$(dirname "$0")/.." || exit

# Check if flutter command is available
if ! command -v flutter &> /dev/null; then
    echo "Flutter is not installed or not in PATH"
    exit 1
fi

# Run unit tests
echo "Running unit tests..."
flutter test --coverage

if [ $? -ne 0 ]; then
    echo "Unit tests failed!"
    exit 1
else
    echo "Unit tests passed!"
fi

# Run widget tests (if any)
echo "Running widget tests..."
flutter test --target test/widget/

if [ $? -ne 0 ]; then
    echo "Widget tests failed!"
    exit 1
else
    echo "Widget tests passed!"
fi

# Generate coverage report
echo "Generating coverage report..."
if [ -f "coverage/lcov.info" ]; then
    echo "Coverage report generated at coverage/lcov.info"
else
    echo "Coverage file not found, skipping report generation"
fi

echo "All tests completed successfully at $(date)"