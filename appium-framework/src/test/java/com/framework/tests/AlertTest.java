package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.listeners.RetryAnalyzer;
import com.framework.pages.android.AlertPageAndroid;
import com.framework.pages.android.HomePageAndroid;
import com.framework.pages.interfaces.IAlertPage;
import com.framework.pages.interfaces.IHomePage;
import org.testng.Assert;
import org.testng.annotations.BeforeMethod;
import org.testng.annotations.Test;

/**
 * AlertTest - Tests for Alert/Dialog functionality.
 *
 * ═══ NAVIGATION BEFORE TESTS ═══
 *
 * Unlike HomeTest which starts on the home screen, AlertTest needs to
 * NAVIGATE to the alerts screen first. This is done in navigateToAlerts()
 * which runs after BaseTest.setUp() creates the driver.
 *
 * Android path: API Demos → App → Alert Dialogs
 * iOS path: UIKitCatalog → Alert Views
 */
public class AlertTest extends BaseTest {

    private IAlertPage alertPage;

    @BeforeMethod(alwaysRun = true, dependsOnMethods = "setUp")
    public void navigateToAlerts() {
        IHomePage homePage = getHomePage();

        if (platform.equalsIgnoreCase("android")) {
            // Navigate: Home → App → Alert Dialogs
            homePage.navigateToSection("App");
            homePage.navigateToSection("Alert Dialogs");
        } else {
            // Navigate: Home → Alert Views
            homePage.navigateToSection("Alert Views");
        }

        alertPage = getAlertPage();
    }

    @Test(description = "Verify simple alert can be triggered",
          groups = {"smoke", "alerts"},
          retryAnalyzer = RetryAnalyzer.class)
    public void testTriggerSimpleAlert() {
        alertPage.triggerSimpleAlert();

        Assert.assertTrue(alertPage.isAlertPresent(),
            "Alert should be displayed after triggering");
    }

    @Test(description = "Verify alert can be accepted (OK)",
          groups = {"regression", "alerts"})
    public void testAcceptAlert() {
        alertPage.triggerSimpleAlert();
        alertPage.acceptAlert();

        // After accepting, alert should be gone
        Assert.assertFalse(alertPage.isAlertPresent(),
            "Alert should be dismissed after accepting");
    }

    @Test(description = "Verify alert can be dismissed (Cancel)",
          groups = {"regression", "alerts"})
    public void testDismissAlert() {
        alertPage.triggerSimpleAlert();
        alertPage.dismissAlert();

        Assert.assertFalse(alertPage.isAlertPresent(),
            "Alert should be dismissed after canceling");
    }
}
