package com.framework.pages;

import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;
import org.openqa.selenium.Dimension;
import org.openqa.selenium.WebElement;
import org.openqa.selenium.interactions.PointerInput;
import org.openqa.selenium.interactions.Sequence;
import org.openqa.selenium.support.ui.ExpectedConditions;
import org.openqa.selenium.support.ui.WebDriverWait;

import java.time.Duration;
import java.util.List;

/**
 * BasePage - Abstract base class for all Page Objects.
 *
 * ═══ HOW IT WORKS ═══
 *
 * This is an ABSTRACT CLASS. You never create a BasePage directly.
 * Every page class (LoginPageAndroid, AlertsPageIOS, etc.) EXTENDS this.
 * When they extend it, they INHERIT all these methods (tap, type, getText, etc.)
 *
 * ═══ WHY ABSTRACT? ═══
 *
 * Because a "generic page" makes no sense on its own. It has no locators,
 * no screen-specific logic. It exists only to provide REUSABLE ACTIONS
 * that every page needs. This is INHERITANCE in action.
 *
 * ═══ WHAT EACH PAGE ADDS ═══
 *
 * Each concrete page class adds:
 * 1. LOCATORS (By objects) - where elements are on that specific screen
 * 2. ACTION METHODS - what a user can DO on that screen (enterText, tapSubmit)
 * These action methods internally call BasePage's generic methods (tap, type)
 *
 * ═══ THE KEY INSIGHT FOR INTERVIEWS ═══
 *
 * Test classes call PAGE METHODS (page.enterUsername("test")).
 * Page methods call BASE PAGE METHODS (this.type(usernameField, "test")).
 * Base page methods call DRIVER METHODS (driver.findElement(locator).sendKeys(text)).
 *
 * This chain means: Tests never touch elements. Pages never manage waits manually.
 * Everything is layered and reusable.
 */
public abstract class BasePage {

    protected AppiumDriver driver;
    protected WebDriverWait wait;

    public BasePage(AppiumDriver driver) {
        this.driver = driver;
        this.wait = new WebDriverWait(driver, Duration.ofSeconds(30));
    }

    // ═══ CORE INTERACTION METHODS ═══

    /**
     * Wait for element to be visible, then return it.
     * VISIBLE means: present in hierarchy AND displayed on screen.
     */
    protected WebElement waitForElement(By locator) {
        return wait.until(ExpectedConditions.visibilityOfElementLocated(locator));
    }

    /**
     * Wait for element to be clickable (visible + enabled), then return it.
     * Use this before clicking. Prevents clicking disabled/covered elements.
     */
    protected WebElement waitForClickable(By locator) {
        return wait.until(ExpectedConditions.elementToBeClickable(locator));
    }

    /**
     * Tap/click an element after waiting for it to be clickable.
     */
    protected void tap(By locator) {
        waitForClickable(locator).click();
    }

    /**
     * Clear a text field and type new text.
     */
    protected void type(By locator, String text) {
        WebElement element = waitForElement(locator);
        element.clear();
        element.sendKeys(text);
    }

    /**
     * Get text from an element.
     */
    protected String getText(By locator) {
        return waitForElement(locator).getText();
    }

    /**
     * Get an attribute value from an element.
     */
    protected String getAttribute(By locator, String attribute) {
        return waitForElement(locator).getAttribute(attribute);
    }

    /**
     * Check if an element is displayed (with a short timeout).
     * Returns false instead of throwing exception if not found.
     */
    protected boolean isDisplayed(By locator) {
        try {
            WebDriverWait shortWait = new WebDriverWait(driver, Duration.ofSeconds(5));
            shortWait.until(ExpectedConditions.visibilityOfElementLocated(locator));
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    /**
     * Wait for element to disappear (useful for loading spinners).
     */
    protected void waitForInvisibility(By locator) {
        wait.until(ExpectedConditions.invisibilityOfElementLocated(locator));
    }

    /**
     * Find multiple elements.
     */
    protected List<WebElement> findElements(By locator) {
        return driver.findElements(locator);
    }

    // ═══ GESTURE METHODS (W3C Actions API) ═══

    /**
     * Swipe up (scroll down to reveal content below).
     * Uses W3C Actions API - the Appium 2.x standard for gestures.
     */
    protected void swipeUp() {
        performSwipe(0.8, 0.2);
    }

    /**
     * Swipe down (scroll up to reveal content above).
     */
    protected void swipeDown() {
        performSwipe(0.2, 0.8);
    }

    private void performSwipe(double startYPercent, double endYPercent) {
        Dimension size = driver.manage().window().getSize();
        int centerX = size.width / 2;
        int startY = (int) (size.height * startYPercent);
        int endY = (int) (size.height * endYPercent);

        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence swipe = new Sequence(finger, 1);
        swipe.addAction(finger.createPointerMove(Duration.ZERO,
            PointerInput.Origin.viewport(), centerX, startY));
        swipe.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        swipe.addAction(finger.createPointerMove(Duration.ofMillis(800),
            PointerInput.Origin.viewport(), centerX, endY));
        swipe.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(swipe));
    }

    /**
     * Long press on an element for N seconds.
     */
    protected void longPress(By locator, int durationMs) {
        WebElement element = waitForElement(locator);
        PointerInput finger = new PointerInput(PointerInput.Kind.TOUCH, "finger");
        Sequence longPress = new Sequence(finger, 1);
        longPress.addAction(finger.createPointerMove(Duration.ZERO,
            PointerInput.Origin.element(element), 0, 0));
        longPress.addAction(finger.createPointerDown(PointerInput.MouseButton.LEFT.asArg()));
        longPress.addAction(finger.createPointerMove(Duration.ofMillis(durationMs),
            PointerInput.Origin.element(element), 0, 0));
        longPress.addAction(finger.createPointerUp(PointerInput.MouseButton.LEFT.asArg()));
        driver.perform(List.of(longPress));
    }

    // ═══ UTILITY METHODS ═══

    /**
     * Hide the soft keyboard if visible.
     */
    protected void hideKeyboard() {
        try {
            driver.hideKeyboard();
        } catch (Exception e) {
            // Keyboard might not be visible - ignore
        }
    }

    /**
     * Navigate back (Android back button or iOS swipe-back).
     */
    protected void navigateBack() {
        driver.navigate().back();
    }
}
