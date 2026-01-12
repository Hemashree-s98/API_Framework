# API Test Automation Framework - Architecture & Design

## Architecture Overview

### Layered Architecture
```
┌─────────────────────────────────────┐
│   Test Cases (Test Layer)           │
│  - AmazonSNSAPITest                 │
│  - AmazonSQSAPITest                 │
└────────────┬────────────────────────┘
             │
┌────────────▼────────────────────────┐
│   Base Test Layer                   │
│  - BaseApiTest                      │
│  - Common test methods              │
│  - Test lifecycle management        │
└────────────┬────────────────────────┘
             │
┌────────────▼────────────────────────┐
│   API Client Layer                  │
│  - ApiClient (REST calls)           │
│  - Request building                 │
│  - Response extraction              │
└────────────┬────────────────────────┘
             │
┌────────────▼────────────────────────┐
│   Utility & Configuration Layer      │
│  - JsonUtils                        │
│  - ResponseUtils                    │
│  - TestDataUtils                    │
│  - ApiConfig (Spring Boot)          │
└────────────┬────────────────────────┘
             │
┌────────────▼────────────────────────┐
│   Reporting & Logging Layer         │
│  - ReportManager (ExtentReports)   │
│  - TestListener (TestNG)            │
│  - Logback Configuration            │
└────────────┬────────────────────────┘
             │
┌────────────▼────────────────────────┐
│   REST API Layer                    │
│  - REST Assured                     │
│  - Target API Endpoints             │
└─────────────────────────────────────┘
```

## Design Patterns Used

### 1. Page Object Model Alternative
- **BaseApiTest**: Similar concept but for API endpoints
- Centralized request methods
- Reusable API operations

### 2. Builder Pattern
- `RequestSpecBuilder` for building requests
- Configuration management

### 3. Singleton Pattern
- `ReportManager` for ExtentReports instance
- Logger instances

### 4. Factory Pattern
- `ApiClient` creates and manages request specifications
- `TestDataUtils` generates various test data types

### 5. Listener Pattern
- `TestListener` implements TestNG lifecycle
- Decoupled test execution logging

## Component Interactions

### Test Execution Flow
```
1. TestNG executes test method
   ↓
2. TestListener.onTestStart() - Log test start
   ↓
3. BaseApiTest.setUp() - Initialize API client
   ↓
4. Test method executes
   ├─ Prepare test data (TestDataUtils)
   ├─ Make API request (ApiClient → REST Assured)
   ├─ Process response (ResponseUtils)
   ├─ Assert results
   └─ Log to report (ReportManager)
   ↓
5. BaseApiTest.tearDown() - Reset client
   ↓
6. TestListener.onTestSuccess/Failure/Skip()
   ↓
7. TestListener.onFinish() - Generate report
```

### Configuration Flow
```
1. Spring Boot application starts
   ↓
2. application.properties loaded
   ↓
3. @ConfigurationProperties binds to ApiConfig
   ↓
4. ApiClient autowired with ApiConfig
   ↓
5. ApiClient initializes with config values
```

## Key Components

### ApiClient
```
Responsibilities:
- Build request specifications
- Manage API base URL and timeouts
- Handle HTTP methods
- Request/response logging
```

### BaseApiTest
```
Responsibilities:
- Setup/teardown API client
- Provide common HTTP methods
- Assertion helpers
- Response verification
```

### ReportManager
```
Responsibilities:
- Initialize ExtentReports
- Create test entries
- Log test steps (pass/fail/skip)
- Generate HTML report
```

### TestDataUtils
```
Responsibilities:
- Generate random emails
- Generate usernames/passwords
- Generate UUIDs
- Generate random numbers/strings
```

## Dependencies & Libraries

### REST API Testing
```
REST Assured
├─ HTTP request building
├─ Response assertions
├─ JSON path evaluation
└─ Request/response logging
```

### JSON Processing
```
Jackson + Gson
├─ JSON serialization/deserialization
├─ Pretty printing
├─ JSON path navigation
└─ Type conversion
```

### Logging
```
Logback + SLF4J
├─ Console output
├─ File output with rotation
├─ Async appender for performance
└─ Configurable log levels
```

### Reporting
```
ExtentReports
├─ HTML report generation
├─ Test status tracking
├─ Step-by-step logging
└─ System information
```

## Configuration Management

### Property Sources (Priority Order)
1. Command-line arguments
2. System properties
3. application.properties (classpath)
4. Environment variables

### Configuration Categories
```
api.*                   - API settings
logging.*              - Logging settings
report.*               - Report settings
test.*                 - Test data settings
```

## Error Handling Strategy

### Test Level
```java
try {
    // Test execution
} catch (Exception e) {
    ReportManager.logFail(test, e.getMessage());
    throw e;
} finally {
    ReportManager.endTest(test);
}
```

### API Client Level
```
Validation → Execution → Response Extraction → Error Handling
```

## Extensibility Points

### Adding New Test Types
```
1. Create new test class extending BaseApiTest
2. Implement test methods with @Test annotation
3. Use helper methods from base class
4. Add to TestNG suite XML
```

### Adding New Utilities
```
1. Create new utility class in utils package
2. Implement static helper methods
3. Import and use in tests
```

### Custom Reporting
```
1. Extend ReportManager functionality
2. Add custom ExtentReports configurations
3. Create custom listeners if needed
```

## Performance Considerations

### Parallel Execution
- Configure thread-count in TestNG XML
- Independent tests can run concurrently
- Resource contention avoided through isolation

### Async Logging
- Non-blocking log writes
- Queue-based async appender
- Improves test execution performance

### Connection Management
- REST Assured handles connection pooling
- Configurable timeouts
- Request specification reuse

## Security Considerations

1. **Credentials Management**
   - Use environment variables for sensitive data
   - Don't hardcode API keys/passwords
   - Configure via application.properties

2. **HTTPS Support**
   - REST Assured supports SSL/TLS
   - Certificate validation configurable
   - Secure communication by default

3. **Request Logging**
   - Sensitive data can be masked
   - Configure logging levels appropriately
   - Review logs before sharing

## Scalability

### Horizontal Scaling
- Run multiple instances of test suites
- Distribute tests across CI/CD agents
- Parallel execution within suite

### Vertical Scaling
- Increase thread count in TestNG
- Add more resources to test machine
- Configure async logging appropriately

---

**Document Version**: 1.0
**Last Updated**: January 2026

