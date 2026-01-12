package org.example.utils;

import org.apache.commons.lang3.RandomStringUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Utility class for test data generation.
 */
public class TestDataUtils {
    private static final Logger logger = LoggerFactory.getLogger(TestDataUtils.class);

    /**
     * Generate a random email.
     */
    public static String generateRandomEmail() {
        return "test_" + UUID.randomUUID().toString().substring(0, 8) + "@example.com";
    }

    /**
     * Generate a random username.
     */
    public static String generateRandomUsername() {
        return "user_" + RandomStringUtils.randomAlphanumeric(10).toLowerCase();
    }

    /**
     * Generate a random password.
     */
    public static String generateRandomPassword() {
        return RandomStringUtils.randomAlphanumeric(12);
    }

    /**
     * Generate a UUID.
     */
    public static String generateUUID() {
        return UUID.randomUUID().toString();
    }

    /**
     * Generate a random number within range.
     */
    public static int generateRandomNumber(int min, int max) {
        return min + (int) (Math.random() * (max - min + 1));
    }

    /**
     * Generate current timestamp.
     */
    public static String getCurrentTimestamp() {
        return LocalDateTime.now().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME);
    }

    /**
     * Generate random alphanumeric string.
     */
    public static String generateRandomString(int length) {
        return RandomStringUtils.randomAlphanumeric(length);
    }
}

