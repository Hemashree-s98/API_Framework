package org.example.listener;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Placeholder listener in main sources to avoid TestNG compile dependency for production code.
 * The real TestNG listener lives under src/test so it's only used during tests.
 */
public class TestListener {
    private static final Logger logger = LoggerFactory.getLogger(TestListener.class);

    public static void onStart(String suiteName) {
        logger.info("[Placeholder] Test suite started: {}", suiteName);
    }

    public static void onFinish(String suiteName) {
        logger.info("[Placeholder] Test suite finished: {}", suiteName);
    }
}
