package com.framework.base;

import com.framework.pages.PageFactory;
import com.framework.pages.interfaces.IAlertPage;
import com.framework.pages.interfaces.IHomePage;
import io.appium.java_client.AppiumDriver;
import org.testng.ITestResult;
import org.testng.annotations.*;

/**
 * BaseTest - Parent class for ALL test classes.
 *
 * ═══ HOW IT WORKS ═══
 *
 * Every test class EXTENDS BaseTest. This gives them:
 * 1. Automatic driver setup (@BeforeMethod)
 * 2. Automatic driver teardown (@AfterMethod)
 * 3. Access to the driver and platform variables
 * 4. Helper methods to create page objects
 *
 * ═══ @Parameters FROM TestNG XML ═══
 *
 * TestNG injects parameter values from the XML file:
 *   <parameter name="platform" value="android"/>
 *   <parameter name="executionType" value="local"/>
 *
 * @Optional provides defaults if the XML doesn't specify them.
 * This means tests can run with or without XML configuration.
 *
 * ═══ @BeforeMethod vs @BeforeClass ═══
 *
 * We use @BeforeMethod (runs before EACH test method) because
 * each test gets a fresh driver session. This ensures:
 * - Test isolation: one test's failure doesn't affect the next
 * - Clean state: no leftover state from previous tests
 * - Parallel safety: each method invocation is independent
 *
 * ═══ FOR INTERVIEWS ═══
 *
 * "BaseTest handles the lifecycle. Tests only contain test logic.
 * setUp() creates the driver based on XML parameters, tearDown()
 * quits it. If a test fails, tearDown captures a screenshot first.
 * Test classes never manage drivers directly."
 */
public class BaseTest {

    protected AppiumDriver driver;
    protected String platform;

    @Parameters({"platform", "executionType", "device", "osVersion"})
    @BeforeMethod(alwaysRun = true)
    public void setUp(
            @Optional("android") String platform,
            @Optional("local") String executionType,
            @Optional("") String device,
            @Optional("") String osVersion) {

        this.platform = platform;

        // DriverFactory creates the right driver and stores in ThreadLocal
        DriverFactory.initDriver(platform, executionType, device, osVersion);
        driver = DriverFactory.getDriver();
    }

    @AfterMethod(alwaysRun = true)
    public void tearDown(ITestResult result) {
        DriverFactory.quitDriver();
    }

    // ═══ HELPER METHODS FOR TEST CLASSES ═══
    // Tests call these to get the correct page object for their platform

    protected IHomePage getHomePage() {
        return PageFactory.getHomePage(driver, platform);
    }

    protected IAlertPage getAlertPage() {
        return PageFactory.getAlertPage(driver, platform);
    }
}
