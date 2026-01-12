package org.example.client;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.config.HttpClientConfig;
import io.restassured.config.RestAssuredConfig;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.example.config.ApiConfig;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * REST API Client for making API requests with configuration management.
 */
@Component
public class ApiClient {
    private static final Logger logger = LoggerFactory.getLogger(ApiClient.class);

    @Autowired
    private ApiConfig apiConfig;

    // Setter for tests to inject ApiConfig when Spring isn't used
    public void setApiConfig(ApiConfig apiConfig) {
        this.apiConfig = apiConfig;
    }

    private RequestSpecification requestSpec;

    /**
     * Initialize the API client with default configuration.
     */
    public void initialize() {
        logger.info("Initializing API Client with base URL: {}", apiConfig.getBaseUrl());

        if (apiConfig == null) {
            throw new IllegalStateException("ApiConfig must be set before initializing ApiClient");
        }

        RestAssuredConfig config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", apiConfig.getConnectionTimeout() * 1000)
                        .setParam("http.socket.timeout", apiConfig.getConnectionTimeout() * 1000)
                );

        requestSpec = new RequestSpecBuilder()
                .setBaseUri(apiConfig.getBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .setConfig(config)
                .build();

        RestAssured.requestSpecification = requestSpec;
    }

    /**
     * Get the configured request specification.
     */
    public RequestSpecification getRequestSpec() {
        if (requestSpec == null) {
            initialize();
        }
        return requestSpec;
    }

    /**
     * Build request specification with additional headers.
     */
    public RequestSpecification buildRequestWithHeaders(Map<String, String> headers) {
        RestAssuredConfig config = RestAssuredConfig.config()
                .httpClient(HttpClientConfig.httpClientConfig()
                        .setParam("http.connection.timeout", apiConfig.getConnectionTimeout() * 1000)
                        .setParam("http.socket.timeout", apiConfig.getConnectionTimeout() * 1000)
                );

        RequestSpecBuilder builder = new RequestSpecBuilder()
                .setBaseUri(apiConfig.getBaseUrl())
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .setConfig(config);

        if (headers != null && !headers.isEmpty()) {
            headers.forEach(builder::addHeader);
        }

        return builder.build();
    }

    /**
     * Reset request specification to default.
     */
    public void reset() {
        initialize();
    }
}
