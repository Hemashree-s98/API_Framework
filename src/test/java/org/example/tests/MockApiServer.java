package org.example.tests;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import com.sun.net.httpserver.HttpServer;

import java.io.IOException;
import java.io.OutputStream;
import java.net.InetSocketAddress;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.Executors;

/**
 * Simple in-memory HTTP server to emulate minimal responses for SQS endpoints used in tests.
 * This is test-only helper that runs on port 8080 and serves endpoints:
 * - /sqs/send-message -> returns 200 with JSON containing MessageId
 * - /sqs/receive-message -> returns 200 with an empty Messages array
 * - /sqs/delete-message -> returns 200 OK
 */
public class MockApiServer {
    private HttpServer server;

    public void start(int port) throws IOException {
        server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/sqs/send-message", new SendMessageHandler());
        server.createContext("/sqs/receive-message", new ReceiveMessageHandler());
        server.createContext("/sqs/delete-message", new DeleteMessageHandler());
        // SNS endpoints
        server.createContext("/sns/publish", new SnsPublishHandler());
        server.createContext("/sns/create-topic", new SnsCreateTopicHandler());
        server.createContext("/sns/get-topic-attributes", new SnsGetAttributesHandler());
        server.createContext("/sns/delete-topic", new SnsDeleteTopicHandler());
        server.setExecutor(Executors.newCachedThreadPool());
        server.start();
    }

    public void stop() {
        if (server != null) {
            server.stop(0);
        }
    }

    static class SendMessageHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response = "{ \"MessageId\": \"12345-abcdef\" }";
            sendJsonResponse(exchange, 200, response);
        }
    }

    static class ReceiveMessageHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response = "{ \"Messages\": [] }";
            sendJsonResponse(exchange, 200, response);
        }
    }

    static class DeleteMessageHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response = "{ \"Success\": true }";
            sendJsonResponse(exchange, 200, response);
        }
    }

    // SNS handlers
    static class SnsPublishHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response = "{ \"MessageId\": \"sns-12345\" }";
            sendJsonResponse(exchange, 200, response);
        }
    }

    static class SnsCreateTopicHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response = "{ \"TopicArn\": \"arn:aws:sns:us-east-1:123456789012:my-new-topic\" }";
            sendJsonResponse(exchange, 200, response);
        }
    }

    static class SnsGetAttributesHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response = "{ \"Attributes\": { \"DisplayName\": \"My New Topic\" } }";
            sendJsonResponse(exchange, 200, response);
        }
    }

    static class SnsDeleteTopicHandler implements HttpHandler {
        @Override
        public void handle(HttpExchange exchange) throws IOException {
            String response = "{ \"Success\": true }";
            sendJsonResponse(exchange, 200, response);
        }
    }

    private static void sendJsonResponse(HttpExchange exchange, int statusCode, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.getResponseHeaders().add("Content-Type", "application/json; charset=UTF-8");
        exchange.sendResponseHeaders(statusCode, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(bytes);
        }
    }
}
