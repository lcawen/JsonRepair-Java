#!/bin/bash

# JSONRepair Spring Boot Demo Script
# This script demonstrates the API endpoints

BASE_URL="http://localhost:8080/api/v1/jsonrepair"

echo "=== JSONRepair Spring Boot Demo ==="
echo

# Check if the service is running
echo "1. Health Check"
curl -s "$BASE_URL/health"
echo
echo

# Test 1: Missing quotes
echo "2. Test: Missing quotes around keys"
echo "Input: {name: 'John', age: 30}"
curl -s -X POST "$BASE_URL/repair/simple" \
  -H "Content-Type: text/plain" \
  -d "{name: 'John', age: 30}"
echo
echo

# Test 2: Python constants
echo "3. Test: Python constants"
echo "Input: {'name': 'John', 'active': True, 'value': None}"
curl -s -X POST "$BASE_URL/repair/simple" \
  -H "Content-Type: text/plain" \
  -d "{'name': 'John', 'active': True, 'value': None}"
echo
echo

# Test 3: Comments
echo "4. Test: Comments"
echo "Input: {'name': 'John' /* comment */, 'age': 30}"
curl -s -X POST "$BASE_URL/repair/simple" \
  -H "Content-Type: text/plain" \
  -d "{'name': 'John' /* comment */, 'age': 30}"
echo
echo

# Test 4: MongoDB functions
echo "5. Test: MongoDB functions"
echo "Input: NumberLong(2)"
curl -s -X POST "$BASE_URL/repair/simple" \
  -H "Content-Type: text/plain" \
  -d "NumberLong(2)"
echo
echo

# Test 5: Full response with validation
echo "6. Test: Full response with validation"
echo "Input: {name: 'John', age: 30}"
curl -s -X POST "$BASE_URL/repair" \
  -H "Content-Type: application/json" \
  -d '{
    "jsonText": "{name: \"John\", age: 30}",
    "validate": true
  }'
echo
echo

# Test 6: JSON validation
echo "7. Test: JSON validation"
echo "Input: {\"name\": \"John\", \"age\": 30}"
curl -s -X POST "$BASE_URL/validate" \
  -H "Content-Type: text/plain" \
  -d '{"name": "John", "age": 30}'
echo
echo

echo "=== Demo completed ===" 