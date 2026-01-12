package org.example.tests;

import io.restassured.RestAssured;
import io.restassured.response.Response;
import org.example.client.ApiClient;
import org.example.config.ApiConfig;
import org.example.reporting.ReportManager;
import org.example.utils.ResponseUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.annotations.AfterClass;
import org.testng.annotations.BeforeClass;

import java.io.IOException;
import java.util.Map;

import static io.restassured.RestAssured.given;

/**
 * Base class for all API tests providing common functionality.
 */
public class BaseApiTest {
    protected static final Logger logger = LoggerFactory.getLogger(BaseApiTest.class);

    protected ApiClient apiClient;

    protected ApiConfig apiConfig;

    // Test mock server
    private static MockApiServer mockServer;

    @BeforeClass
    public void setUp() {
        logger.info("Setting up API test environment");
        // Start mock server on configured port (default 8080 for test properties)
        if (mockServer == null) {
            mockServer = new MockApiServer();
            try {
                mockServer.start(8080);
                logger.info("Mock API server started on port 8080");
            } catch (IOException e) {
                logger.error("Failed to start mock server", e);
                throw new RuntimeException(e);
            }
        }

        // Create ApiConfig for tests (match src/test/resources/application-test.properties)
        apiConfig = new ApiConfig();
        apiConfig.setBaseUrl("http://localhost:8080");
        apiConfig.setTimeout(30);
        apiConfig.setConnectionTimeout(10);

        // Instantiate ApiClient and inject config
        apiClient = new ApiClient();
        apiClient.setApiConfig(apiConfig);
        apiClient.initialize();
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();
    }

    @AfterClass
    public void tearDown() {
        logger.info("Tearing down API test environment");
        if (apiClient != null) {
            apiClient.reset();
        }
        if (mockServer != null) {
            mockServer.stop();
            mockServer = null;
            logger.info("Mock API server stopped");
        }
    }

    /**
     * Helper method to make GET request.
     */
    protected Response getRequest(String endpoint) {
        return given()
                .spec(apiClient.getRequestSpec())
                .when()
                .get(endpoint)
                .then()
                .extract()
                .response();
    }

    /**
     * Helper method to make POST request.
     */
    protected Response postRequest(String endpoint, Object body) {
        return given()
                .spec(apiClient.getRequestSpec())
                .body(body)
                .when()
                .post(endpoint)
                .then()
                .extract()
                .response();
    }

    /**
     * Helper method to make PUT request.
     */
    protected Response putRequest(String endpoint, Object body) {
        return given()
                .spec(apiClient.getRequestSpec())
                .body(body)
                .when()
                .put(endpoint)
                .then()
                .extract()
                .response();
    }

    /**
     * Helper method to make DELETE request.
     */
    protected Response deleteRequest(String endpoint) {
        return given()
                .spec(apiClient.getRequestSpec())
                .when()
                .delete(endpoint)
                .then()
                .extract()
                .response();
    }

    /**
     * Helper method to make PATCH request.
     */
    protected Response patchRequest(String endpoint, Object body) {
        return given()
                .spec(apiClient.getRequestSpec())
                .body(body)
                .when()
                .patch(endpoint)
                .then()
                .extract()
                .response();
    }

    /**
     * Helper method to make GET request with query parameters.
     */
    protected Response getRequest(String endpoint, Map<String, String> queryParams) {
        io.restassured.specification.RequestSpecification spec = given()
                .spec(apiClient.getRequestSpec());
        if (queryParams != null) {
            queryParams.forEach(spec::queryParam);
        }
        return spec.when().get(endpoint).then().extract().response();
    }

    /**
     * Helper method to make DELETE request with query parameters.
     */
    protected Response deleteRequest(String endpoint, Map<String, String> queryParams) {
        io.restassured.specification.RequestSpecification spec = given()
                .spec(apiClient.getRequestSpec());
        if (queryParams != null) {
            queryParams.forEach(spec::queryParam);
        }
        return spec.when().delete(endpoint).then().extract().response();
    }

    /**
     * Verify successful response.
     */
    protected void verifySuccessfulResponse(Response response) {
        ResponseUtils.logResponseDetails(response);
        org.testng.Assert.assertTrue(ResponseUtils.isSuccessful(response),
                "Expected successful response but got: " + response.getStatusCode());
    }

    /**
     * Verify response status code.
     */
    protected void verifyStatusCode(Response response, int expectedCode) {
        int actualCode = response.getStatusCode();
        org.testng.Assert.assertEquals(actualCode, expectedCode,
                "Expected status code " + expectedCode + " but got " + actualCode);
    }
}
