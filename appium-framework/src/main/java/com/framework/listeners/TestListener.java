package com.framework.listeners;

import com.aventstack.extentreports.ExtentReports;
import com.aventstack.extentreports.ExtentTest;
import com.aventstack.extentreports.Status;
import com.framework.base.DriverFactory;
import com.framework.utils.ExtentReportManager;
import com.framework.utils.ScreenshotUtils;
import org.testng.*;

/**
 * TestListener - Hooks into TestNG lifecycle for reporting and screenshots.
 *
 * ═══ HOW IT WORKS ═══
 *
 * TestNG fires events at specific points in the test lifecycle:
 * - onStart: Suite begins → Create the report instance
 * - onTestStart: A test method begins → Create an ExtentTest entry
 * - onTestSuccess: Test passed → Log PASS in report
 * - onTestFailure: Test failed → Capture screenshot, log FAIL in report
 * - onTestSkipped: Test skipped → Log SKIP in report
 * - onFinish: Suite ends → Flush report (write HTML file)
 *
 * ═══ ThreadLocal<ExtentTest> ═══
 * Each parallel thread gets its own ExtentTest object via ThreadLocal.
 * Without this, parallel tests would overwrite each other's report entries.
 * Same concept as ThreadLocal<AppiumDriver> in DriverFactory.
 *
 * ═══ REGISTRATION ═══
 * This listener is registered in the TestNG XML:
 *   <listeners><listener class-name="com.framework.listeners.TestListener"/></listeners>
 */
public class TestListener implements ITestListener {

    private static ExtentReports extent;
    private static final ThreadLocal<ExtentTest> test = new ThreadLocal<>();

    @Override
    public void onStart(ITestContext context) {
        // Called once when the <suite> starts
        extent = ExtentReportManager.createInstance("target/extent-report.html");
    }

    @Override
    public void onTestStart(ITestResult result) {
        // Called before each @Test method
        String testName = result.getMethod().getMethodName();
        String description = result.getMethod().getDescription();
        String className = result.getTestClass().getName();

        ExtentTest extentTest = extent.createTest(
            className + " :: " + testName,
            description != null ? description : ""
        );

        // Add platform/device info from TestNG parameters
        String platform = result.getTestContext().getCurrentXmlTest()
            .getParameter("platform");
        String device = result.getTestContext().getCurrentXmlTest()
            .getParameter("device");

        if (platform != null) extentTest.assignCategory(platform.toUpperCase());
        if (device != null) extentTest.assignDevice(device);

        test.set(extentTest);
    }

    @Override
    public void onTestSuccess(ITestResult result) {
        test.get().log(Status.PASS,
            "Test PASSED: " + result.getMethod().getMethodName());
    }

    @Override
    public void onTestFailure(ITestResult result) {
        ExtentTest extentTest = test.get();
        extentTest.log(Status.FAIL, "Test FAILED: " + result.getThrowable().getMessage());

        // Capture screenshot on failure
        try {
            String base64 = ScreenshotUtils.captureBase64(DriverFactory.getDriver());
            if (base64 != null) {
                extentTest.addScreenCaptureFromBase64String(base64, "Failure Screenshot");
            }
        } catch (Exception e) {
            extentTest.log(Status.WARNING, "Could not capture screenshot: " + e.getMessage());
        }

        // Also save to file for archiving
        ScreenshotUtils.capture(DriverFactory.getDriver(), result.getName());
    }

    @Override
    public void onTestSkipped(ITestResult result) {
        test.get().log(Status.SKIP,
            "Test SKIPPED: " + result.getThrowable().getMessage());
    }

    @Override
    public void onFinish(ITestContext context) {
        // Called once when the <suite> ends → write the HTML report
        extent.flush();
    }
}
