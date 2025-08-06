# JSONRepair Spring Boot

A Java Spring Boot implementation of the JSONRepair library for repairing invalid JSON documents.

## Overview

This project is a Java conversion of the original JavaScript [jsonrepair](https://github.com/josdejong/jsonrepair) library, providing the same core functionality for repairing invalid JSON documents but with a Spring Boot REST API interface.

## Features

The following issues can be fixed:

- Add missing quotes around keys
- Add missing escape characters
- Add missing commas
- Add missing closing brackets
- Repair truncated JSON
- Replace single quotes with double quotes
- Replace special quote characters like `"..."` with regular double quotes
- Replace special white space characters with regular spaces
- Replace Python constants `None`, `True`, and `False` with `null`, `true`, and `false`
- Strip trailing commas
- Strip comments like `/* ... */` and `// ...`
- Strip fenced code blocks like ` ```json` and ` ``` `
- Strip ellipsis in arrays and objects like `[1, 2, 3, ...]`
- Strip JSONP notation like `callback({ ... })`
- Strip escape characters from an escaped string like `{\"stringified\": \"content\"}`
- Strip MongoDB data types like `NumberLong(2)` and `ISODate("2012-12-19T06:01:17.171Z")`
- Concatenate strings like `"long text" + "more text on next line"`
- Turn newline delimited JSON into a valid JSON array

## Quick Start

### Prerequisites

- Java 17 or higher
- Maven 3.6 or higher

### Building the Application

```bash
cd java
mvn clean install
```

### Running the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8080`

## API Endpoints

### 1. Repair JSON (Full Response)

**POST** `/api/v1/jsonrepair/repair`

Request body:
```json
{
  "jsonText": "{name: 'John', age: 30}",
  "validate": true
}
```

Response:
```json
{
  "originalJson": "{name: 'John', age: 30}",
  "repairedJson": "{\"name\": \"John\", \"age\": 30}",
  "isValid": true,
  "error": null,
  "errorPosition": 0,
  "processingTimeMs": 15
}
```

### 2. Repair JSON (Simple)

**POST** `/api/v1/jsonrepair/repair/simple`

Request body (plain text):
```
{name: 'John', age: 30}
```

Response (plain text):
```json
{"name": "John", "age": 30}
```

### 3. Validate JSON

**POST** `/api/v1/jsonrepair/validate`

Request body (plain text):
```json
{"name": "John", "age": 30}
```

Response:
```
true
```

### 4. Health Check

**GET** `/api/v1/jsonrepair/health`

Response:
```
JSON Repair Service is running
```

## Examples

### Example 1: Missing Quotes

```bash
curl -X POST http://localhost:8080/api/v1/jsonrepair/repair/simple \
  -H "Content-Type: text/plain" \
  -d "{name: 'John', age: 30}"
```

Result:
```json
{"name": "John", "age": 30}
```

### Example 2: Python Constants

```bash
curl -X POST http://localhost:8080/api/v1/jsonrepair/repair/simple \
  -H "Content-Type: text/plain" \
  -d "{'name': 'John', 'active': True, 'value': None}"
```

Result:
```json
{"name": "John", "active": true, "value": null}
```

### Example 3: Comments

```bash
curl -X POST http://localhost:8080/api/v1/jsonrepair/repair/simple \
  -H "Content-Type: text/plain" \
  -d "{'name': 'John' /* comment */, 'age': 30}"
```

Result:
```json
{"name": "John", "age": 30}
```

### Example 4: MongoDB Functions

```bash
curl -X POST http://localhost:8080/api/v1/jsonrepair/repair/simple \
  -H "Content-Type: text/plain" \
  -d "NumberLong(2)"
```

Result:
```json
2
```

## Project Structure

```
java/
├── src/
│   ├── main/
│   │   ├── java/
│   │   │   └── com/
│   │   │       └── jsonrepair/
│   │   │           ├── JsonRepairApplication.java
│   │   │           ├── controller/
│   │   │           │   └── JsonRepairController.java
│   │   │           ├── core/
│   │   │           │   └── JsonRepair.java
│   │   │           ├── dto/
│   │   │           │   ├── JsonRepairRequest.java
│   │   │           │   └── JsonRepairResponse.java
│   │   │           ├── exception/
│   │   │           │   └── JsonRepairException.java
│   │   │           └── util/
│   │   │               └── StringUtils.java
│   │   └── resources/
│   │       └── application.yml
│   └── test/
│       └── java/
│           └── com/
│               └── jsonrepair/
│                   └── core/
│                       └── JsonRepairTest.java
├── pom.xml
└── README.md
```

## Core Components

### JsonRepair
The main class containing the JSON repair logic. This is a direct conversion of the original JavaScript implementation.

### JsonRepairController
REST API controller providing HTTP endpoints for JSON repair operations.

### StringUtils
Utility class for string operations and character classification used during JSON repair.

### JsonRepairException
Custom exception class for handling JSON repair errors with position information.

## Testing

Run the tests with:

```bash
mvn test
```

The test suite includes comprehensive tests for all major repair scenarios.

## Building JAR

To build a standalone JAR file:

```bash
mvn clean package
```

The JAR file will be created in the `target/` directory and can be run with:

```bash
java -jar target/jsonrepair-spring-1.0.0.jar
```

## Configuration

The application can be configured via `application.yml` or environment variables:

- `server.port`: HTTP server port (default: 8080)
- `logging.level.com.jsonrepair`: Logging level for the application

## Comparison with Original JavaScript Version

This Java implementation maintains the same core logic and repair capabilities as the original JavaScript version, but provides:

1. **REST API Interface**: HTTP endpoints for easy integration
2. **Spring Boot Integration**: Modern Java framework with built-in features
3. **Better Error Handling**: Structured exception handling with position information
4. **Validation**: Built-in JSON validation capabilities
5. **Monitoring**: Health checks and metrics endpoints
6. **Type Safety**: Strong typing with Java

## License

This project is licensed under the ISC License, same as the original JavaScript version. 