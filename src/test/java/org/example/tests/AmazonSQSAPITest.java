package org.example.tests;

import io.restassured.response.Response;
import org.example.reporting.ReportManager;
import org.example.utils.JsonUtils;
import org.example.utils.TestDataUtils;
import org.testng.annotations.Test;
import com.relevantcodes.extentreports.ExtentTest;

import java.util.HashMap;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Example test class for Amazon SQS API (Simple Queue Service).
 */
public class AmazonSQSAPITest extends BaseApiTest {

    private ExtentTest test;
    private static final String SQS_ENDPOINT = "/sqs";
    private static final String SEND_MESSAGE_ENDPOINT = SQS_ENDPOINT + "/send-message";
    private static final String RECEIVE_MESSAGE_ENDPOINT = SQS_ENDPOINT + "/receive-message";
    private static final String DELETE_MESSAGE_ENDPOINT = SQS_ENDPOINT + "/delete-message";

    @Test(description = "Test SQS Send Message")
    public void testSendMessage() {
        test = ReportManager.createTest("SQS Send Message", "Test sending a message to SQS queue");

        try {
            ReportManager.logStep(test, "Step 1: Prepare message payload");
            String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/my-queue";
            String messageBody = "{"
                    + "\"QueueUrl\": \"" + queueUrl + "\","
                    + "\"MessageBody\": \"Hello from SQS\","
                    + "\"DelaySeconds\": 0"
                    + "}";
            ReportManager.logStep(test, "Message: " + JsonUtils.prettyPrintJson(messageBody));

            ReportManager.logStep(test, "Step 2: Send POST request");
            Response response = postRequest(SEND_MESSAGE_ENDPOINT, messageBody);

            ReportManager.logStep(test, "Step 3: Verify response");
            verifySuccessfulResponse(response);

            ReportManager.logStep(test, "Step 4: Verify MessageId in response");
            String responseBody = response.getBody().asString();
            org.testng.Assert.assertTrue(responseBody.contains("MessageId"),
                    "Response should contain MessageId");

            ReportManager.logPass(test, "Message sent successfully to SQS");
            logger.info("SQS Send Message test passed");
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            logger.error("SQS Send Message test failed", e);
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }

    @Test(description = "Test SQS Receive Message")
    public void testReceiveMessage() {
        test = ReportManager.createTest("SQS Receive Message", "Test receiving messages from SQS queue");

        try {
            ReportManager.logStep(test, "Step 1: Prepare receive request");
            String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/my-queue";

            ReportManager.logStep(test, "Step 2: Send GET request");
            Map<String, String> queryParams = new HashMap<>();
            queryParams.put("QueueUrl", queueUrl);
            queryParams.put("MaxNumberOfMessages", "10");
            Response response = getRequest(RECEIVE_MESSAGE_ENDPOINT, queryParams);

            ReportManager.logStep(test, "Step 3: Verify response");
            verifySuccessfulResponse(response);

            ReportManager.logPass(test, "Messages received successfully");
            logger.info("SQS Receive Message test passed");
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            logger.error("SQS Receive Message test failed", e);
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }

    @Test(description = "Test SQS Delete Message")
    public void testDeleteMessage() {
        test = ReportManager.createTest("SQS Delete Message", "Test deleting a message from SQS queue");

        try {
            ReportManager.logStep(test, "Step 1: Prepare delete request");
            String queueUrl = "https://sqs.us-east-1.amazonaws.com/123456789012/my-queue";
            String receiptHandle = TestDataUtils.generateRandomString(50);

            ReportManager.logStep(test, "Step 2: Send DELETE request");
            Map<String, String> delParams = new HashMap<>();
            delParams.put("QueueUrl", queueUrl);
            delParams.put("ReceiptHandle", receiptHandle);
            Response response = deleteRequest(DELETE_MESSAGE_ENDPOINT, delParams);

            ReportManager.logStep(test, "Step 3: Verify response");
            verifyStatusCode(response, 200);

            ReportManager.logPass(test, "Message deleted successfully");
            logger.info("SQS Delete Message test passed");
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            logger.error("SQS Delete Message test failed", e);
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }
}
