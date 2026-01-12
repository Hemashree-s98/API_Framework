
package org.example.tests;

import io.restassured.response.Response;
import org.example.reporting.ReportManager;
import org.example.utils.JsonUtils;
import org.testng.annotations.Test;
import com.relevantcodes.extentreports.ExtentTest;

import static io.restassured.RestAssured.given;

/**
 * Example test class for JSONPlaceholder Posts API.
 * Base URI should be: https://jsonplaceholder.typicode.com
 * Endpoints verified:
 *  - GET /posts/1 (exact field validation)
 *  - GET /posts (list)
 *  - POST /posts (create - mock, returns 201)
 *  - PUT /posts/{id} (update - mock, returns 200)
 *  - PATCH /posts/{id} (partial update - mock, returns 200)
 *  - DELETE /posts/{id} (delete - mock, returns 200)
 *  - Response time for GET /posts/1
 */
public class JsonPlaceholderPostsAPITest extends BaseApiTest {

    private ExtentTest test;

    private static final String POSTS_ENDPOINT = "https://jsonplaceholder.typicode.com/posts";
    private static final String POST_BY_ID_ENDPOINT = POSTS_ENDPOINT + "/{id}";

    @Test(description = "GET /posts - Verify list and basic structure")
    public void testListPosts() {
        test = ReportManager.createTest("JSONPlaceholder - List Posts", "Verify list endpoint /posts");

        try {
            ReportManager.logStep(test, "Step 1: Send GET request to /posts");
            Response response = given()
                    .spec(apiClient.getRequestSpec())
                    .when()
                    .get(POSTS_ENDPOINT)
                    .then()
                    .extract()
                    .response();

            ReportManager.logStep(test, "Step 2: Verify status 200");
            verifyStatusCode(response, 200);

            String body = response.getBody().asString();
            ReportManager.logStep(test, "Response Body (truncated):\n" +
                    JsonUtils.prettyPrintJson(body.substring(0, Math.min(body.length(), 500)) + "..."));

            ReportManager.logStep(test, "Step 3: Verify JSON array contains at least one known item");
            org.testng.Assert.assertTrue(body.startsWith("["),
                    "Response should be a JSON array");
            org.testng.Assert.assertTrue(body.contains("\"id\": 1"), "List should contain post with id=1");

            ReportManager.logPass(test, "List posts validated successfully");
            logger.info("List Posts test passed");
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            logger.error("List Posts test failed", e);
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }

    @Test(description = "POST /posts - Create Post (mock) returns 201")
    public void testCreatePost() {
        test = ReportManager.createTest("JSONPlaceholder - Create Post", "Create a post (mock) and verify 201");

        try {
            ReportManager.logStep(test, "Step 1: Prepare create payload");
            String payload = "{"
                    + "\"title\": \"foo\","
                    + "\"body\": \"bar\","
                    + "\"userId\": 1"
                    + "}";
            ReportManager.logStep(test, "Payload:\n" + JsonUtils.prettyPrintJson(payload));

            ReportManager.logStep(test, "Step 2: Send POST request to /posts");
            Response response = postRequest(POSTS_ENDPOINT, payload);

            ReportManager.logStep(test, "Step 3: Verify response status code 201");
            verifyStatusCode(response, 201);

            String body = response.getBody().asString();
            ReportManager.logStep(test, "Response Body:\n" + JsonUtils.prettyPrintJson(body));
            org.testng.Assert.assertTrue(body.contains("\"id\""),
                    "Response should contain a generated 'id'");

            ReportManager.logPass(test, "Create post (mock) succeeded");
            logger.info("Create Post test passed");
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            logger.error("Create Post test failed", e);
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }

    @Test(description = "PUT /posts/{id} - Update Post (mock) returns 200")
    public void testUpdatePost_Put() {
        test = ReportManager.createTest("JSONPlaceholder - Update Post (PUT)", "Update post via PUT (mock)");

        try {
            String id = "1";

            ReportManager.logStep(test, "Step 1: Prepare update payload");
            String updatePayload = "{"
                    + "\"id\": " + id + ","
                    + "\"title\": \"updated title\","
                    + "\"body\": \"updated body\","
                    + "\"userId\": 1"
                    + "}";
            ReportManager.logStep(test, "Update Payload:\n" + JsonUtils.prettyPrintJson(updatePayload));

            ReportManager.logStep(test, "Step 2: Send PUT /posts/{id}");
            Response response = given()
                    .spec(apiClient.getRequestSpec())
                    .contentType("application/json")
                    .pathParam("id", id)
                    .body(updatePayload)
                    .when()
                    .put(POST_BY_ID_ENDPOINT)
                    .then()
                    .extract()
                    .response();

            ReportManager.logStep(test, "Step 3: Verify status 200 and updated fields");
            verifyStatusCode(response, 200);
            String body = response.getBody().asString();
            org.testng.Assert.assertTrue(body.contains("\"title\": \"updated title\""), "Title should be updated");
            org.testng.Assert.assertTrue(body.contains("\"body\": \"updated body\""), "Body should be updated");

            ReportManager.logPass(test, "PUT update (mock) validated");
            logger.info("Update Post (PUT) test passed");
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            logger.error("Update Post (PUT) test failed", e);
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }

    @Test(description = "PATCH /posts/{id} - Partial Update (mock) returns 200")
    public void testPartialUpdatePost_Patch() {
        test = ReportManager.createTest("JSONPlaceholder - Partial Update (PATCH)", "Partial update post via PATCH (mock)");

        try {
            String id = "1";

            ReportManager.logStep(test, "Step 1: Prepare partial update payload");
            String patchPayload = "{"
                    + "\"title\": \"patched title\""
                    + "}";
            ReportManager.logStep(test, "Patch Payload:\n" + JsonUtils.prettyPrintJson(patchPayload));

            ReportManager.logStep(test, "Step 2: Send PATCH /posts/{id}");
            Response response = given()
                    .spec(apiClient.getRequestSpec())
                    .contentType("application/json")
                    .pathParam("id", id)
                    .body(patchPayload)
                    .when()
                    .patch(POST_BY_ID_ENDPOINT)
                    .then()
                    .extract()
                    .response();

            ReportManager.logStep(test, "Step 3: Verify status 200 and patched field");
            verifyStatusCode(response, 200);
            String body = response.getBody().asString();
            org.testng.Assert.assertTrue(body.contains("\"title\": \"patched title\""), "Title should be patched");

            ReportManager.logPass(test, "PATCH update (mock) validated");
            logger.info("Partial Update (PATCH) test passed");
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            logger.error("Partial Update (PATCH) test failed", e);
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }

    @Test(description = "DELETE /posts/{id} - Delete (mock) returns 200")
    public void testDeletePost() {
        test = ReportManager.createTest("JSONPlaceholder - Delete Post", "Delete post (mock) and verify 200");

        try {
            String id = "1";

            ReportManager.logStep(test, "Step 1: Send DELETE /posts/{id}");
            Response response = given()
                    .spec(apiClient.getRequestSpec())
                    .pathParam("id", id)
                    .when()
                    .delete(POST_BY_ID_ENDPOINT)
                    .then()
                    .extract()
                    .response();

            // JSONPlaceholder usually returns 200 with empty body {}
            ReportManager.logStep(test, "Step 2: Verify status 200");
            verifyStatusCode(response, 200);

            ReportManager.logPass(test, "Delete post (mock) validated");
            logger.info("Delete Post test passed");
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            logger.error("Delete Post test failed", e);
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }

    @Test(description = "Response Time - GET /posts/1")
    public void testGetPostResponseTime() {
        test = ReportManager.createTest("JSONPlaceholder - Response Time", "Measure response time for GET /posts/1");

        try {
            ReportManager.logStep(test, "Step 1: Send GET /posts/1 and measure time");
            Response response = given()
                    .spec(apiClient.getRequestSpec())
                    .when()
                    .get(POSTS_ENDPOINT + "/1")
                    .then()
                    .extract()
                    .response();

            long responseTime = response.getTime();
            ReportManager.logStep(test, "Response Time: " + responseTime + " ms");

            org.testng.Assert.assertTrue(responseTime < 3000,
                    "Response time should be less than 3 seconds but was " + responseTime + " ms");

            ReportManager.logPass(test, "GET /posts/1 response time within limits");
            logger.info("Response time test passed - {} ms", responseTime);
        } catch (Exception e) {
            ReportManager.logFail(test, "Test failed: " + e.getMessage());
            logger.error("Response Time test failed", e);
            throw e;
        } finally {
            ReportManager.endTest(test);
        }
    }
}
