package org.example.tests;

import io.restassured.response.Response;
import org.example.reporting.ReportManager;
import org.example.utils.JsonUtils;
import org.testng.annotations.Test;
import com.relevantcodes.extentreports.ExtentTest;

import static io.restassured.RestAssured.given;

/**
 * Example test class for Amazon SNS API (Simple Notification Service).
 * Demonstrates API testing with common operations.
 */
public class AmazonSNSAPITest extends BaseApiTest {

    private ExtentTest test;
    private static final String SNS_ENDPOINT = "/sns";
    private static final String PUBLISH_ENDPOINT = SNS_ENDPOINT + "/publish";
    private static final String CREATE_TOPIC_ENDPOINT = SNS_ENDPOINT + "/create-topic";

    @Test(description = "Test SNS Publish Message")
    public void testPublishMessage() {
        test = ReportManager.createTest("SNS Publish Message", "Test publishing a message to SNS topic");

        try {
            ReportManager.logStep(test, "Step 1: Prepare publish request payload");
            String payload = "{"
                    + "\"TopicArn\": \"arn:aws:sns:us-east-1:123456789012:my-topic\","
                    + "\"Message\": \"Test message\","
                    + "\"Subject\": \"Test Subject\""
                    + "}";
            ReportManager.logStep(test, "Payload: " + JsonUtils.prettyPrintJson(payload));

            ReportManager.logStep(test, "Step 2: Send POST request to publish endpoint");
            Response response = postRequest(PUBLISH_ENDPOINT, payload);

            ReportManager.logStep(test, "Step 3: Verify response status code");
            verifyStatusCode(response, 200);

            ReportManager.logPass(test, "Message published successfully");
            logger.info("SNS Publish test passed");
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            logger.error("SNS Publish test failed", e);
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }

    @Test(description = "Test SNS Create Topic")
    public void testCreateTopic() {
        test = ReportManager.createTest("SNS Create Topic", "Test creating a new SNS topic");

        try {
            ReportManager.logStep(test, "Step 1: Prepare create topic request");
            String payload = "{"
                    + "\"Name\": \"my-new-topic\","
                    + "\"Attributes\": {\"DisplayName\": \"My New Topic\"}"
                    + "}";
            ReportManager.logStep(test, "Payload: " + JsonUtils.prettyPrintJson(payload));

            ReportManager.logStep(test, "Step 2: Send POST request to create topic endpoint");
            Response response = postRequest(CREATE_TOPIC_ENDPOINT, payload);

            ReportManager.logStep(test, "Step 3: Verify response");
            verifySuccessfulResponse(response);

            ReportManager.logStep(test, "Step 4: Verify response contains TopicArn");
            String responseBody = response.getBody().asString();
            org.testng.Assert.assertTrue(responseBody.contains("TopicArn"),
                    "Response should contain TopicArn");

            ReportManager.logPass(test, "Topic created successfully");
            logger.info("SNS Create Topic test passed");
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            logger.error("SNS Create Topic test failed", e);
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }

    @Test(description = "Test SNS Get Topic Attributes")
    public void testGetTopicAttributes() {
        test = ReportManager.createTest("SNS Get Topic Attributes", "Test retrieving topic attributes");

        try {
            ReportManager.logStep(test, "Step 1: Prepare request parameters");
            String topicArn = "arn:aws:sns:us-east-1:123456789012:my-topic";

            ReportManager.logStep(test, "Step 2: Send GET request");
            Response response = given()
                    .spec(apiClient.getRequestSpec())
                    .queryParam("TopicArn", topicArn)
                    .when()
                    .get(SNS_ENDPOINT + "/get-topic-attributes")
                    .then()
                    .extract()
                    .response();

            ReportManager.logStep(test, "Step 3: Verify response status");
            verifySuccessfulResponse(response);

            ReportManager.logPass(test, "Topic attributes retrieved successfully");
            logger.info("SNS Get Topic Attributes test passed");
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            logger.error("SNS Get Topic Attributes test failed", e);
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }

    @Test(description = "Test SNS Delete Topic")
    public void testDeleteTopic() {
        test = ReportManager.createTest("SNS Delete Topic", "Test deleting an SNS topic");

        try {
            ReportManager.logStep(test, "Step 1: Prepare delete request");
            String topicArn = "arn:aws:sns:us-east-1:123456789012:my-topic";

            ReportManager.logStep(test, "Step 2: Send DELETE request");
            Response response = given()
                    .spec(apiClient.getRequestSpec())
                    .queryParam("TopicArn", topicArn)
                    .when()
                    .delete(SNS_ENDPOINT + "/delete-topic")
                    .then()
                    .extract()
                    .response();

            ReportManager.logStep(test, "Step 3: Verify response status");
            verifyStatusCode(response, 200);

            ReportManager.logPass(test, "Topic deleted successfully");
            logger.info("SNS Delete Topic test passed");
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            logger.error("SNS Delete Topic test failed", e);
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }

    @Test(description = "Test SNS Response Time")
    public void testPublishResponseTime() {
        test = ReportManager.createTest("SNS Response Time", "Test API response time");

        try {
            ReportManager.logStep(test, "Step 1: Prepare request payload");
            String payload = "{"
                    + "\"TopicArn\": \"arn:aws:sns:us-east-1:123456789012:my-topic\","
                    + "\"Message\": \"Performance test message\""
                    + "}";

            ReportManager.logStep(test, "Step 2: Send request and measure response time");
            Response response = postRequest(PUBLISH_ENDPOINT, payload);
            long responseTime = response.getTime();

            ReportManager.logStep(test, "Response Time: " + responseTime + " ms");
            org.testng.Assert.assertTrue(responseTime < 5000,
                    "Response time should be less than 5 seconds but was " + responseTime + " ms");

            ReportManager.logPass(test, "Response time is within acceptable limits");
            logger.info("SNS Response Time test passed - Time: {} ms", responseTime);
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            logger.error("SNS Response Time test failed", e);
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }
}

