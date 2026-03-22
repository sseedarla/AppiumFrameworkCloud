package com.framework.pages.ios;

import com.framework.pages.BasePage;
import com.framework.pages.interfaces.IAlertPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;

/**
 * AlertPageIOS - Handles alerts in UIKitCatalog app.
 *
 * Path in UIKitCatalog: Alert Views (or Alert Controller)
 */
public class AlertPageIOS extends BasePage implements IAlertPage {

    private final By simpleAlertButton = AppiumBy.accessibilityId("Simple");
    private final By okAction = AppiumBy.accessibilityId("OK");
    private final By cancelAction = AppiumBy.accessibilityId("Cancel");
    private final By confirmAction = AppiumBy.accessibilityId("Confirm");

    public AlertPageIOS(AppiumDriver driver) {
        super(driver);
    }

    @Override
    public IAlertPage triggerSimpleAlert() {
        tap(simpleAlertButton);
        return this;
    }

    @Override
    public String getAlertTitle() {
        try {
            // iOS alerts have a specific structure
            By alertTitleLocator = AppiumBy.iOSNsPredicateString(
                "type == 'XCUIElementTypeStaticText' AND name CONTAINS 'title'"
            );
            return getText(alertTitleLocator);
        } catch (Exception e) {
            return "";
        }
    }

    @Override
    public String getAlertMessage() {
        try {
            By messageLoc = AppiumBy.className("XCUIElementTypeStaticText");
            return getText(messageLoc);
        } catch (Exception e) {
            return "";
        }
    }

    @Override
    public IAlertPage acceptAlert() {
        try {
            if (isDisplayed(okAction)) {
                tap(okAction);
            } else if (isDisplayed(confirmAction)) {
                tap(confirmAction);
            }
        } catch (Exception e) {
            driver.switchTo().alert().accept();
        }
        return this;
    }

    @Override
    public IAlertPage dismissAlert() {
        try {
            if (isDisplayed(cancelAction)) {
                tap(cancelAction);
            }
        } catch (Exception e) {
            driver.switchTo().alert().dismiss();
        }
        return this;
    }

    @Override
    public boolean isAlertPresent() {
        try {
            driver.switchTo().alert();
            return true;
        } catch (Exception e) {
            return false;
        }
    }
}
