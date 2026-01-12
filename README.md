# API Test Automation Framework

## Overview
A comprehensive Gradle-based test automation framework for API testing using Amazon Simple APIs (SNS, SQS). Built with Spring Boot, TestNG, and REST Assured.

## Project Structure

```
API2/
├── src/
│   ├── main/
│   │   ├── java/org/example/
│   │   │   ├── Main.java                    # Spring Boot application entry point
│   │   │   ├── client/
│   │   │   │   └── ApiClient.java           # REST API client
│   │   │   ├── config/
│   │   │   │   └── ApiConfig.java           # API configuration properties
│   │   │   ├── reporting/
│   │   │   │   └── ReportManager.java       # ExtentReports manager
│   │   │   └── utils/
│   │   │       ├── JsonUtils.java           # JSON processing utilities
│   │   │       ├── ResponseUtils.java       # API response utilities
│   │   │       └── TestDataUtils.java       # Test data generation
│   │   └── resources/
│   │       ├── application.properties       # Main application config
│   │       └── logback.xml                  # Logging configuration
│   └── test/
│       ├── java/org/example/
│       │   ├── listener/
│       │   │   └── TestListener.java        # TestNG listener
│       │   └── tests/
│       │       ├── BaseApiTest.java         # Base test class
│       │       ├── AmazonSNSAPITest.java    # SNS API tests
│       │       └── AmazonSQSAPITest.java    # SQS API tests
│       └── resources/
│           ├── application-test.properties  # Test configuration
│           ├── testng.xml                   # Main test suite
│           ├── testng-sns.xml               # SNS test suite
│           └── testng-sqs.xml               # SQS test suite
├── build.gradle                             # Gradle configuration
└── settings.gradle                          # Gradle settings
```

## Key Features

### 1. **Spring Boot Integration**
- Dependency injection with Spring Framework
- Configuration management with Spring Boot properties
- Component auto-scanning

### 2. **TestNG Framework**
- Multiple test suite configurations (SNS, SQS, combined)
- Parallel test execution with configurable thread count
- Test lifecycle management with listeners

### 3. **REST API Testing**
- REST Assured for API calls
- Built-in request/response logging
- Support for GET, POST, PUT, DELETE, PATCH methods
- Response validation and assertions

### 4. **Logging & Reporting**
- Logback with rolling file appenders
- Async logging for better performance
- ExtentReports HTML reports
- Test execution tracking with detailed logs

### 5. **Utilities**
- JSON processing (Jackson & Gson)
- Test data generation utilities
- Response analysis tools
- API configuration management

## Technologies & Dependencies

### Build Tool
- **Gradle**: Build automation with wrapper

### Frameworks
- **Spring Boot 3.2.1**: Dependency injection & configuration
- **TestNG 7.9.0**: Test framework
- **REST Assured 5.4.0**: REST API testing

### Libraries
- **Jackson 2.16.1**: JSON data binding
- **Gson 2.10.1**: JSON processing
- **Logback 1.5.0**: Logging framework
- **ExtentReports 2.41.2**: Test reporting
- **Apache POI 5.2.5**: Excel report generation
- **Apache Commons Lang3**: Utility functions
- **Guava 32.1.3**: Collection utilities

## Getting Started

### Prerequisites
- JDK 11 or higher
- Gradle 7.x or higher (included with wrapper)

### Installation

1. **Clone or navigate to the project**
   ```bash
   cd API2
   ```

2. **Build the project**
   ```bash
   ./gradlew build
   ```

3. **Verify build**
   ```bash
   ./gradlew clean build --info
   ```

## Configuration

### API Configuration (application.properties)
```properties
api.base.url=http://localhost:8080
api.timeout=30
api.connection.timeout=10
```

### Logging Configuration (logback.xml)
- Console appender for real-time logs
- File appender with rolling policy
- Async appender for performance
- Configurable log levels per package

## Running Tests

### Run All Tests
```bash
./gradlew test
```

### Run SNS Tests Only
```bash
./gradlew test --tests "*SNS*"
```

### Run SQS Tests Only
```bash
./gradlew test --tests "*SQS*"
```

### Run with Specific Suite
```bash
./gradlew test -DsuiteXmlFile=src/test/resources/testng-sns.xml
```

### Run with Custom Properties
```bash
./gradlew test --args='-Dapi.base.url=http://custom-url:8080'
```

## Test Structure

### BaseApiTest Class
Provides common functionality for all API tests:
- API client initialization
- Helper methods for HTTP requests (GET, POST, PUT, DELETE, PATCH)
- Response verification methods
- Logging and error handling

### Example: SNS Test Suite

```java
@Test(description = "Test SNS Publish Message")
public void testPublishMessage() {
    test = ReportManager.createTest("SNS Publish Message", "Test publishing a message");
    
    try {
        // Prepare request
        String payload = "{...}";
        
        // Make API call
        Response response = postRequest(PUBLISH_ENDPOINT, payload);
        
        // Verify response
        verifyStatusCode(response, 200);
        
        // Log success
        ReportManager.logPass(test, "Message published successfully");
    } catch (Exception e) {
        ReportManager.logFail(test, "Test failed: " + e.getMessage());
        throw e;
    } finally {
        ReportManager.endTest(test);
    }
}
```

## Reporting

### Test Reports Location
- **ExtentReports HTML**: `test-reports/extent-report.html`
- **Application Logs**: `logs/application.log`
- **Rolling Logs**: `logs/app.%d{yyyy-MM-dd}.%i.log.gz`

### Report Contents
- Test execution summary (passed, failed, skipped)
- Detailed test logs with timestamps
- Response times and status codes
- System information and environment details

## Extending the Framework

### Adding New API Tests

1. **Create a new test class extending BaseApiTest**
   ```java
   public class NewAPITest extends BaseApiTest {
       @Test
       public void testNewFeature() {
           // Test implementation
       }
   }
   ```

2. **Add to TestNG suite**
   ```xml
   <class name="org.example.tests.NewAPITest"/>
   ```

3. **Use ExtentReports for reporting**
   ```java
   test = ReportManager.createTest("Test Name", "Description");
   ReportManager.logPass(test, "Success message");
   ```

### Adding Custom Utilities

Create new utility classes in `src/main/java/org/example/utils/`:
```java
public class CustomUtils {
    public static String customMethod() {
        // Implementation
    }
}
```

## Best Practices

1. **Test Naming**: Use descriptive names that clearly indicate what is being tested
2. **Logging**: Always log request/response details for debugging
3. **Assertions**: Use meaningful assertion messages
4. **Data**: Use `TestDataUtils` for generating test data
5. **Configuration**: Externalize configuration in properties files
6. **Reporting**: Always wrap tests with ExtentReports logging

## Troubleshooting

### Build Issues
```bash
# Clean rebuild
./gradlew clean build --refresh-dependencies

# Check dependencies
./gradlew dependencies
```

### Test Execution Issues
```bash
# Run with verbose logging
./gradlew test --info

# Check gradle version
./gradlew --version
```

### Configuration Issues
- Verify `application.properties` exists in `src/main/resources/`
- Check API base URL configuration
- Ensure network connectivity to API endpoints

## CI/CD Integration

### GitHub Actions Example
```yaml
name: API Tests
on: [push, pull_request]
jobs:
  test:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v2
      - uses: actions/setup-java@v2
        with:
          java-version: '11'
      - run: ./gradlew test
```

## Performance Tuning

### Parallel Execution
Adjust in TestNG XML suites:
```xml
<suite parallel="tests" thread-count="4">
```

### Async Logging
Configured in `logback.xml` for non-blocking log writes

### Connection Pooling
Managed by REST Assured RequestSpecification

## Version Information

- **Framework Version**: 1.0-SNAPSHOT
- **Java Target**: 11+
- **Gradle**: 7.x+
- **Spring Boot**: 3.2.1

## Support & Maintenance

For issues or improvements:
1. Check logs in `logs/` directory
2. Review test reports in `test-reports/`
3. Verify configuration properties
4. Check API endpoint availability

## Additional Resources

- [REST Assured Documentation](https://rest-assured.io/)
- [TestNG Documentation](https://testng.org/)
- [Spring Boot Documentation](https://spring.io/projects/spring-boot)
- [ExtentReports Documentation](https://extentreports.com/)

---

**Created**: January 2026
**Framework Name**: API Test Automation Framework
**Status**: Production Ready

