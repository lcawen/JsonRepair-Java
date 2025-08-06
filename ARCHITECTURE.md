# JSONRepair Spring Boot Architecture

## Overview

This document describes the architecture of the Java Spring Boot implementation of the JSONRepair library.

## Architecture Overview

The Java version maintains the same core logic as the original JavaScript implementation while providing a modern Spring Boot REST API interface.

```
┌─────────────────────────────────────────────────────────────┐
│                    Spring Boot Application                 │
├─────────────────────────────────────────────────────────────┤
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────┐ │
│  │   Controller    │  │   Core Logic    │  │   Utils     │ │
│  │   Layer         │  │   (JsonRepair)  │  │ (StringUtils)│ │
│  └─────────────────┘  └─────────────────┘  └─────────────┘ │
│  ┌─────────────────┐  ┌─────────────────┐  ┌─────────────┐ │
│  │   DTO Layer     │  │   Exception     │  │   Tests     │ │
│  │ (Request/Response)│  │   Handling     │  │             │ │
│  └─────────────────┘  └─────────────────┘  └─────────────┘ │
└─────────────────────────────────────────────────────────────┘
```

## Core Components

### 1. JsonRepair (Core Logic)
- **Location**: `com.jsonrepair.core.JsonRepair`
- **Purpose**: Main JSON repair logic, converted from JavaScript
- **Key Features**:
  - Static `jsonrepair(String text)` method
  - Static `isValidJson(String json)` method
  - Internal `JsonRepairParser` class for parsing logic
  - Handles all repair scenarios from the original library

### 2. StringUtils (Utilities)
- **Location**: `com.jsonrepair.util.StringUtils`
- **Purpose**: Character classification and string manipulation utilities
- **Key Features**:
  - Character type checking (whitespace, quotes, delimiters, etc.)
  - String manipulation functions
  - Unicode and special character handling
  - Regex pattern matching for URLs and values

### 3. JsonRepairException (Error Handling)
- **Location**: `com.jsonrepair.exception.JsonRepairException`
- **Purpose**: Custom exception with position information
- **Key Features**:
  - Extends `RuntimeException`
  - Includes error position for debugging
  - Structured error messages

### 4. REST API Layer

#### JsonRepairController
- **Location**: `com.jsonrepair.controller.JsonRepairController`
- **Purpose**: HTTP endpoints for JSON repair operations
- **Endpoints**:
  - `POST /api/v1/jsonrepair/repair` - Full repair with validation
  - `POST /api/v1/jsonrepair/repair/simple` - Simple repair
  - `POST /api/v1/jsonrepair/validate` - JSON validation
  - `GET /api/v1/jsonrepair/health` - Health check

#### DTOs
- **JsonRepairRequest**: Input DTO with validation
- **JsonRepairResponse**: Output DTO with detailed information

### 5. Application Configuration
- **Location**: `com.jsonrepair.JsonRepairApplication`
- **Purpose**: Spring Boot main application class
- **Configuration**: `application.yml` for server and logging settings

## Data Flow

```
HTTP Request → Controller → Core Logic → Response
     ↓              ↓           ↓          ↓
Validation    DTO Mapping   Parsing   Error Handling
     ↓              ↓           ↓          ↓
Response ← Controller ← Result ← Exception
```

## Key Design Decisions

### 1. Static Methods
- Core `JsonRepair` class uses static methods for simplicity
- No state management required for JSON repair operations
- Easy to test and use

### 2. Exception Handling
- Custom `JsonRepairException` with position information
- Structured error responses in REST API
- Graceful handling of repair failures

### 3. Validation
- Input validation using Spring Boot validation
- JSON validation using Jackson ObjectMapper
- Comprehensive test coverage

### 4. REST API Design
- Multiple endpoints for different use cases
- Simple and complex response formats
- Health check for monitoring

## Comparison with JavaScript Version

| Aspect | JavaScript | Java Spring Boot |
|--------|------------|------------------|
| **Core Logic** | Identical | Identical |
| **Interface** | Function calls | REST API |
| **Error Handling** | Exceptions | Structured responses |
| **Validation** | Manual | Built-in |
| **Testing** | Unit tests | Unit + Integration |
| **Deployment** | Node.js | JAR file |
| **Monitoring** | Manual | Health checks |

## Performance Considerations

### Memory Usage
- StringBuilder for efficient string concatenation
- Minimal object creation during parsing
- Efficient character-by-character processing

### CPU Usage
- Single-pass parsing algorithm
- Optimized character classification
- Minimal regex usage

### Scalability
- Stateless operations
- No shared state between requests
- Horizontal scaling possible

## Security Considerations

### Input Validation
- Request size limits
- Input sanitization
- JSON structure validation

### Error Information
- Limited error details in production
- Position information for debugging
- Structured error responses

## Testing Strategy

### Unit Tests
- Core logic testing
- Utility function testing
- Exception handling testing

### Integration Tests
- REST API endpoint testing
- End-to-end workflow testing
- Error scenario testing

## Deployment

### JAR File
```bash
mvn clean package
java -jar target/jsonrepair-spring-1.0.0.jar
```

### Docker (Future)
```dockerfile
FROM openjdk:17-jre-slim
COPY target/jsonrepair-spring-1.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## Monitoring and Observability

### Health Checks
- Application health endpoint
- Database connectivity (if added)
- External service dependencies

### Metrics
- Request count and timing
- Error rates
- Memory usage

### Logging
- Structured logging with SLF4J
- Request/response logging
- Error logging with stack traces

## Future Enhancements

### 1. Streaming Support
- Large file processing
- Chunked responses
- Memory-efficient processing

### 2. Configuration
- Configurable repair options
- Custom validation rules
- Performance tuning parameters

### 3. Caching
- Response caching
- Repair result caching
- Performance optimization

### 4. Authentication
- API key authentication
- Rate limiting
- Access control

## Conclusion

The Java Spring Boot implementation successfully converts the original JavaScript library while adding modern web service capabilities. The architecture maintains the core logic while providing a robust, scalable, and maintainable REST API service. 