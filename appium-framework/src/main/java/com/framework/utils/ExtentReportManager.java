package com.framework.utils;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.reporter.ExtentSparkReporter;
import com.aventstack.extentreports.reporter.configuration.Theme;

/**
 * ExtentReportManager - Configures and provides the Extent Reports instance.
 *
 * ═══ HOW IT WORKS ═══
 * - Singleton pattern: only one ExtentReports instance per test run
 * - ExtentSparkReporter generates the HTML output
 * - System info (OS, Java, Appium) is added for debugging context
 * - TestListener calls createInstance() once at suite start
 * - Each test creates an ExtentTest via the shared instance
 * - flush() at suite end writes everything to the HTML file
 */
public class ExtentReportManager {

    private static ExtentReports extent;

    public static ExtentReports createInstance(String filePath) {
        if (extent == null) {
            ExtentSparkReporter sparkReporter = new ExtentSparkReporter(filePath);
            sparkReporter.config().setTheme(Theme.STANDARD);
            sparkReporter.config().setDocumentTitle("Appium Test Report");
            sparkReporter.config().setReportName("Mobile Automation Results");
            sparkReporter.config().setTimeStampFormat("MMM dd, yyyy HH:mm:ss");

            extent = new ExtentReports();
            extent.attachReporter(sparkReporter);

            // System info for debugging
            extent.setSystemInfo("OS", System.getProperty("os.name"));
            extent.setSystemInfo("Java Version", System.getProperty("java.version"));
            extent.setSystemInfo("Framework", "Appium Cross-Platform");
        }
        return extent;
    }

    public static ExtentReports getInstance() {
        if (extent == null) {
            return createInstance(ConfigReader.get("report.path", "target/extent-report.html"));
        }
        return extent;
    }
}
