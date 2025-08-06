#!/bin/bash

# JSONRepair Spring Boot Build and Run Script

echo "=== Building JSONRepair Spring Boot Application ==="

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "Error: Maven is not installed. Please install Maven first."
    exit 1
fi

# Check if Java 17+ is installed
JAVA_VERSION=$(java -version 2>&1 | head -n 1 | cut -d'"' -f2 | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 17 ]; then
    echo "Error: Java 17 or higher is required. Current version: $JAVA_VERSION"
    exit 1
fi

echo "Java version: $(java -version 2>&1 | head -n 1)"
echo "Maven version: $(mvn -version 2>&1 | head -n 1)"
echo

# Clean and build the project
echo "Cleaning and building the project..."
mvn clean install

if [ $? -ne 0 ]; then
    echo "Error: Build failed!"
    exit 1
fi

echo "Build completed successfully!"
echo

# Run the application
echo "Starting the application..."
echo "The application will be available at: http://localhost:8080"
echo "API endpoints:"
echo "  - POST /api/v1/jsonrepair/repair"
echo "  - POST /api/v1/jsonrepair/repair/simple"
echo "  - POST /api/v1/jsonrepair/validate"
echo "  - GET  /api/v1/jsonrepair/health"
echo
echo "Press Ctrl+C to stop the application"
echo

mvn spring-boot:run 