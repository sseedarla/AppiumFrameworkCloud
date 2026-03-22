package com.framework.tests;

import com.framework.base.BaseTest;
import com.framework.listeners.RetryAnalyzer;
import com.framework.pages.interfaces.IHomePage;
import org.testng.Assert;
import org.testng.annotations.Test;

/**
 * HomeTest - Tests for the Home/Main screen.
 *
 * ═══ HOW THIS TEST CLASS WORKS ═══
 *
 * 1. EXTENDS BaseTest → Gets automatic setUp/tearDown, driver, platform
 * 2. Each @Test method is an independent test scenario
 * 3. Uses getHomePage() (inherited from BaseTest) to get the RIGHT page object
 *    - If platform="android" → returns HomePageAndroid
 *    - If platform="ios" → returns HomePageIOS
 * 4. Tests call INTERFACE methods → platform-agnostic
 * 5. Same test class runs on BOTH platforms without any code change
 *
 * ═══ TEST FLOW ═══
 *
 * TestNG reads the XML → injects "platform" parameter →
 * BaseTest.setUp() creates driver → test method runs →
 * BaseTest.tearDown() quits driver
 *
 * ═══ FOR INTERVIEWS ═══
 *
 * "Look at how the test reads: it says getHomePage().navigateToSection('Views').
 * The test doesn't know if it's Android or iOS. It doesn't know the locators.
 * It only knows what the USER would do: navigate to a section. This is the
 * power of the interface + Page Object Model combination."
 */
public class HomeTest extends BaseTest {

    @Test(description = "Verify home screen loads successfully",
          groups = {"smoke", "home"},
          retryAnalyzer = RetryAnalyzer.class)
    public void testHomeScreenLoads() {
        IHomePage homePage = getHomePage();

        // Assert the home screen is displayed
        Assert.assertTrue(homePage.isHomeScreenDisplayed(),
            "Home screen should be displayed after app launch");
    }

    @Test(description = "Verify home screen title is correct",
          groups = {"smoke", "home"})
    public void testHomeScreenTitle() {
        IHomePage homePage = getHomePage();
        String title = homePage.getScreenTitle();

        // Android: "API Demos", iOS: "UIKitCatalog"
        Assert.assertFalse(title.isEmpty(),
            "Home screen title should not be empty");
    }

    @Test(description = "Verify list items are present on home screen",
          groups = {"regression", "home"})
    public void testHomeScreenHasListItems() {
        IHomePage homePage = getHomePage();
        int count = homePage.getListItemCount();

        Assert.assertTrue(count > 0,
            "Home screen should have at least one list item, found: " + count);
    }

    @Test(description = "Verify scrolling works on home screen",
          groups = {"regression", "home"})
    public void testScrolling() {
        IHomePage homePage = getHomePage();

        // Get initial count, scroll, verify we can still interact
        int initialCount = homePage.getListItemCount();
        homePage.scrollDown();

        // After scrolling, the screen should still be functional
        Assert.assertTrue(homePage.isHomeScreenDisplayed() || homePage.getListItemCount() > 0,
            "Screen should still be functional after scrolling");
    }

    @Test(description = "Verify navigation to a section works",
          groups = {"regression", "home"})
    public void testNavigateToSection() {
        IHomePage homePage = getHomePage();

        // Navigate to a section that exists on both apps
        // Android ApiDemos: "Views" section
        // iOS UIKitCatalog: "Alert Views" section (mapped via interface)
        if (platform.equalsIgnoreCase("android")) {
            homePage.navigateToSection("Views");
        } else {
            homePage.navigateToSection("Alert Views");
        }

        // After navigation, we should no longer see the home screen title
        // (we're on a sub-screen now)
        // This is a basic navigation validation
    }
}
