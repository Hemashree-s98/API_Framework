package org.example.utils;

import io.restassured.response.Response;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Utility class for API response operations.
 */
public class ResponseUtils {
    private static final Logger logger = LoggerFactory.getLogger(ResponseUtils.class);

    /**
     * Log response details.
     */
    public static void logResponseDetails(Response response) {
        logger.info("=== API Response ===");
        logger.info("Status Code: {}", response.getStatusCode());
        logger.info("Status Line: {}", response.getStatusLine());
        logger.info("Headers: {}", response.getHeaders());
        logger.info("Response Time: {} ms", response.getTime());
        logger.info("Body: {}", response.getBody().prettyPrint());
    }

    /**
     * Check if response is successful (2xx status code).
     */
    public static boolean isSuccessful(Response response) {
        int statusCode = response.getStatusCode();
        return statusCode >= 200 && statusCode < 300;
    }

    /**
     * Check if response is client error (4xx status code).
     */
    public static boolean isClientError(Response response) {
        int statusCode = response.getStatusCode();
        return statusCode >= 400 && statusCode < 500;
    }

    /**
     * Check if response is server error (5xx status code).
     */
    public static boolean isServerError(Response response) {
        int statusCode = response.getStatusCode();
        return statusCode >= 500 && statusCode < 600;
    }

    /**
     * Get response body as string.
     */
    public static String getResponseBody(Response response) {
        return response.getBody().asString();
    }

    /**
     * Get response header value.
     */
    public static String getHeaderValue(Response response, String headerName) {
        return response.getHeader(headerName);
    }
}

