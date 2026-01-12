package org.example.reporting;

import com.relevantcodes.extentreports.ExtentReports;
import com.relevantcodes.extentreports.ExtentTest;
import com.relevantcodes.extentreports.LogStatus;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.File;

/**
 * Report manager for generating HTML reports using ExtentReports.
 */
public class ReportManager {
    private static final Logger logger = LoggerFactory.getLogger(ReportManager.class);
    private static ExtentReports extentReports;
    private static final String REPORT_PATH = "test-reports/extent-report.html";

    /**
     * Initialize ExtentReports.
     */
    public static void initializeReport() {
        new File("test-reports").mkdirs();
        extentReports = new ExtentReports(REPORT_PATH, true);
        extentReports.addSystemInfo("Environment", "Test")
                .addSystemInfo("Browser", "N/A")
                .addSystemInfo("OS", System.getProperty("os.name"))
                .addSystemInfo("Java Version", System.getProperty("java.version"));
        logger.info("ExtentReports initialized at: {}", REPORT_PATH);
    }

    /**
     * Create a new test in the report.
     */
    public static ExtentTest createTest(String testName, String description) {
        if (extentReports == null) {
            initializeReport();
        }
        return extentReports.startTest(testName, description);
    }

    /**
     * Log test step.
     */
    public static void logStep(ExtentTest test, String step) {
        if (test != null) {
            test.log(LogStatus.INFO, step);
        }
        logger.info(step);
    }

    /**
     * Log pass status.
     */
    public static void logPass(ExtentTest test, String message) {
        if (test != null) {
            test.log(LogStatus.PASS, message);
        }
        logger.info("PASS: {}", message);
    }

    /**
     * Log fail status.
     */
    public static void logFail(ExtentTest test, String message) {
        if (test != null) {
            test.log(LogStatus.FAIL, message);
        }
        logger.error("FAIL: {}", message);
    }

    /**
     * Log skip status.
     */
    public static void logSkip(ExtentTest test, String message) {
        if (test != null) {
            test.log(LogStatus.SKIP, message);
        }
        logger.warn("SKIP: {}", message);
    }

    /**
     * End test and flush report.
     */
    public static void endTest(ExtentTest test) {
        if (extentReports != null && test != null) {
            extentReports.endTest(test);
        }
    }

    /**
     * Flush and close the report.
     */
    public static void flushReport() {
        if (extentReports != null) {
            extentReports.flush();
            extentReports.close();
            logger.info("Report generated at: {}", REPORT_PATH);
        }
    }

    /**
     * Get the ExtentReports instance.
     */
    public static ExtentReports getExtentReports() {
        if (extentReports == null) {
            initializeReport();
        }
        return extentReports;
    }
}

