package org.example.listener;

import org.example.reporting.ReportManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ITestListener;
import org.testng.ITestResult;

/**
 * TestNG listener for test execution lifecycle management (test-scope).
 */
public class TestListener implements ITestListener {
    private static final Logger logger = LoggerFactory.getLogger(TestListener.class);

    @Override
    public void onTestStart(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String testClass = result.getTestClass().getRealClass().getSimpleName();
        logger.info("========== Test Started: {}.{} ==========", testClass, testName);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String testClass = result.getTestClass().getRealClass().getSimpleName();
        long duration = result.getEndMillis() - result.getStartMillis();
        logger.info("✓ Test Passed: {}.{} | Duration: {} ms", testClass, testName, duration);
    }

    @Override
    public void onTestFailure(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String testClass = result.getTestClass().getRealClass().getSimpleName();
        logger.error("✗ Test Failed: {}.{}", testClass, testName);
        if (result.getThrowable() != null) {
            logger.error("Error: {}", result.getThrowable().getMessage());
        }
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        String testName = result.getMethod().getMethodName();
        String testClass = result.getTestClass().getRealClass().getSimpleName();
        logger.warn("⊘ Test Skipped: {}.{}", testClass, testName);
    }

    @Override
    public void onTestFailedButWithinSuccessPercentage(ITestResult result) {
        logger.info("Test failed but within success percentage: {}", result.getMethod().getMethodName());
    }

    @Override
    public void onStart(org.testng.ITestContext context) {
        logger.info("========== Test Suite Started: {} ==========", context.getName());
        ReportManager.initializeReport();
    }

    @Override
    public void onFinish(org.testng.ITestContext context) {
        logger.info("========== Test Suite Finished: {} ==========", context.getName());
        ReportManager.flushReport();
    }
}

