# Contributing Guide

## How to Add New API Tests

### Step 1: Create Test Class

```java
package org.example.tests;

import org.example.reporting.ReportManager;
import org.testng.annotations.Test;
import com.relevantcodes.extentreports.ExtentTest;

public class NewAPITest extends BaseApiTest {
    private ExtentTest test;
    private static final String API_ENDPOINT = "/api/new";
    
    @Test(description = "Test description")
    public void testNewFeature() {
        test = ReportManager.createTest("Test Name", "Test Description");
        try {
            // Test implementation
            ReportManager.logPass(test, "Test passed");
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }
}
```

### Step 2: Add to TestNG Suite

Edit `src/test/resources/testng.xml`:
```xml
<test name="New API Tests" enabled="true">
    <classes>
        <class name="org.example.tests.NewAPITest"/>
    </classes>
</test>
```

### Step 3: Test the Implementation

```bash
./gradlew test --tests "*NewAPI*"
```

## Code Style Guidelines

1. **Naming Conventions**
   - Class names: PascalCase (e.g., `ApiClient`)
   - Method names: camelCase (e.g., `getRequestSpec()`)
   - Constants: UPPER_CASE (e.g., `API_ENDPOINT`)
   - Package names: lowercase (e.g., `org.example.client`)

2. **Documentation**
   - All public methods should have JavaDoc comments
   - Include @param, @return, @throws where applicable
   - Add meaningful comments for complex logic

3. **Code Organization**
   - One class per file
   - Organize methods: public → protected → private
   - Group related methods together

## Test Writing Best Practices

1. **Descriptive Test Names**
   ```java
   // Good
   @Test(description = "Test SNS publish with valid message")
   public void testPublishMessageWithValidPayload()
   
   // Bad
   @Test
   public void test1()
   ```

2. **Arrange-Act-Assert Pattern**
   ```java
   // Arrange - Prepare test data
   String payload = "...";
   
   // Act - Execute action
   Response response = postRequest(endpoint, payload);
   
   // Assert - Verify results
   verifyStatusCode(response, 200);
   ```

3. **Proper Error Handling**
   ```java
   try {
       // Test steps
   } catch (Exception e) {
       ReportManager.logFail(test, "Error: " + e.getMessage());
       throw e;
   } finally {
       ReportManager.endTest(test);
   }
   ```

## Adding Utility Methods

### JsonUtils Extension
```java
public class JsonUtils {
    // Add new static method
    public static boolean hasKey(String json, String key) {
        // Implementation
    }
}
```

### TestDataUtils Extension
```java
public class TestDataUtils {
    // Add new static method
    public static String generateCustomData() {
        // Implementation
    }
}
```

## Configuration Changes

### Adding New Configuration Property

1. Add to `application.properties`:
   ```properties
   custom.property.key=value
   ```

2. Add to `ApiConfig.java`:
   ```java
   private String customProperty;
   
   public String getCustomProperty() {
       return customProperty;
   }
   
   public void setCustomProperty(String customProperty) {
       this.customProperty = customProperty;
   }
   ```

3. Use in code:
   ```java
   String value = apiConfig.getCustomProperty();
   ```

## Testing Your Changes

### Unit Test the Utility
```java
@Test
public void testNewUtility() {
    String result = JsonUtils.newMethod();
    Assert.assertNotNull(result);
}
```

### Run Specific Test Suite
```bash
./gradlew test --tests "*TestClassName*"
```

### Run All Tests
```bash
./gradlew test
```

### Check Test Report
```
test-reports/extent-report.html
```

## Common Issues & Solutions

### Issue: Test fails with "ApiClient not autowired"
**Solution**: Ensure class extends `BaseApiTest` and is in test package

### Issue: Properties not loaded
**Solution**: Verify `application.properties` is in `src/main/resources/`

### Issue: ExtentReports not generating
**Solution**: Ensure `test-reports/` directory exists with proper permissions

### Issue: REST calls timing out
**Solution**: Check `api.connection.timeout` in properties, increase if needed

## Pull Request Checklist

- [ ] Code follows style guidelines
- [ ] All public methods documented
- [ ] Tests are properly named and descriptive
- [ ] Error handling implemented
- [ ] Configuration externalized
- [ ] Logging added appropriately
- [ ] Report generation working
- [ ] All tests passing locally
- [ ] No hardcoded values or credentials
- [ ] Documentation updated if needed

## Review Process

1. Create feature branch from main
2. Make changes and test locally
3. Push to branch and create pull request
4. Address review comments
5. Get approval and merge

---

**Guide Version**: 1.0
**Last Updated**: January 2026

