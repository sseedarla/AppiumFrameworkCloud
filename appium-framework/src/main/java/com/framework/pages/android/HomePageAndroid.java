package com.framework.pages.android;

import com.framework.pages.BasePage;
import com.framework.pages.interfaces.IHomePage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;

/**
 * HomePageAndroid - Android implementation of IHomePage for ApiDemos app.
 *
 * ═══ HOW THIS CLASS WORKS ═══
 *
 * 1. EXTENDS BasePage: Inherits tap(), type(), getText(), swipeUp(), etc.
 * 2. IMPLEMENTS IHomePage: Must provide all methods defined in the interface.
 * 3. DECLARES LOCATORS: By objects specific to ApiDemos Android app.
 * 4. PROVIDES METHODS: Each method combines locators + inherited actions.
 *
 * ═══ LOCATOR CHOICES ═══
 *
 * ApiDemos uses android resource-ids and text attributes.
 * - accessibilityId is preferred when available (cross-platform)
 * - AppiumBy.id() for resource-id based locators (Android-specific)
 * - AppiumBy.androidUIAutomator() for scrolling and complex selectors
 * - XPath as last resort only
 */
public class HomePageAndroid extends BasePage implements IHomePage {

    // ═══ LOCATORS ═══
    // These are By objects (locator definitions), NOT element references.
    // They are resolved fresh every time a method calls tap(locator) or getText(locator).
    // This prevents StaleElementReferenceException.

    private final By screenTitle = AppiumBy.id("android:id/action_bar");
    private final By listItems = AppiumBy.className("android.widget.TextView");

    public HomePageAndroid(AppiumDriver driver) {
        super(driver); // Calls BasePage constructor, sets up driver and wait
    }

    @Override
    public boolean isHomeScreenDisplayed() {
        return isDisplayed(AppiumBy.accessibilityId("API Demos"));
    }

    @Override
    public String getScreenTitle() {
        // ApiDemos shows "API Demos" as the title
        return isHomeScreenDisplayed() ? "API Demos" : "";
    }

    @Override
    public IHomePage navigateToSection(String sectionName) {
        // Use UiAutomator selector to find and tap the section by text.
        // UiScrollable automatically scrolls if the item is off-screen.
        By sectionLocator = AppiumBy.androidUIAutomator(
            "new UiScrollable(new UiSelector().scrollable(true))" +
            ".scrollIntoView(new UiSelector().text(\"" + sectionName + "\"))"
        );
        tap(sectionLocator);
        return this;
    }

    @Override
    public IHomePage scrollDown() {
        swipeUp(); // Inherited from BasePage
        return this;
    }

    @Override
    public int getListItemCount() {
        return findElements(listItems).size();
    }

    // ═══ ANDROID-SPECIFIC METHODS ═══
    // These are NOT in the interface because they are platform-specific.

    /**
     * Navigate into a nested category path.
     * Example: navigatePath("Views", "Controls", "Light Theme")
     */
    public HomePageAndroid navigatePath(String... categories) {
        for (String category : categories) {
            navigateToSection(category);
        }
        return this;
    }
}
