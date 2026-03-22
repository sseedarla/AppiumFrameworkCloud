package com.framework.pages.android;

import com.framework.pages.BasePage;
import com.framework.pages.interfaces.IAlertPage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;

/**
 * AlertPageAndroid - Handles alert dialogs in ApiDemos app.
 *
 * Path in ApiDemos: App > Alert Dialogs
 */
public class AlertPageAndroid extends BasePage implements IAlertPage {

    // Alert trigger buttons in ApiDemos
    private final By okCancelDialog = AppiumBy.accessibilityId("OK Cancel dialog with a message");
    private final By alertTitle = AppiumBy.id("android:id/alertTitle");
    private final By alertMessage = AppiumBy.id("android:id/message");
    private final By okButton = AppiumBy.id("android:id/button1");
    private final By cancelButton = AppiumBy.id("android:id/button2");
    private final By twoButtonsAlert = AppiumBy.accessibilityId("OK Cancel dialog with a long message");

    public AlertPageAndroid(AppiumDriver driver) {
        super(driver);
    }

    @Override
    public IAlertPage triggerSimpleAlert() {
        tap(okCancelDialog);
        return this;
    }

    @Override
    public String getAlertTitle() {
        return getText(alertTitle);
    }

    @Override
    public String getAlertMessage() {
        return getText(alertMessage);
    }

    @Override
    public IAlertPage acceptAlert() {
        tap(okButton);
        return this;
    }

    @Override
    public IAlertPage dismissAlert() {
        tap(cancelButton);
        return this;
    }

    @Override
    public boolean isAlertPresent() {
        return isDisplayed(alertTitle);
    }

    /**
     * Trigger the long message alert (Android-specific test)
     */
    public AlertPageAndroid triggerLongMessageAlert() {
        tap(twoButtonsAlert);
        return this;
    }
}
