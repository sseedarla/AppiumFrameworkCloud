package com.framework.pages.ios;

import com.framework.pages.BasePage;
import com.framework.pages.interfaces.IHomePage;
import io.appium.java_client.AppiumBy;
import io.appium.java_client.AppiumDriver;
import org.openqa.selenium.By;

/**
 * HomePageIOS - iOS implementation of IHomePage for UIKitCatalog app.
 *
 * ═══ iOS LOCATOR STRATEGIES ═══
 *
 * UIKitCatalog uses Apple's UIKit framework. Locators available:
 * - accessibilityId: Maps to accessibilityIdentifier (BEST)
 * - iOSClassChain: Simplified XPath-like syntax for iOS (FAST)
 * - iOSNsPredicateString: NSPredicate queries (FAST, POWERFUL)
 * - XPath: Works but SLOW on iOS (last resort)
 *
 * ═══ KEY DIFFERENCE FROM ANDROID ═══
 *
 * iOS element classes start with "XCUIElementType" prefix:
 * - XCUIElementTypeStaticText (vs android.widget.TextView)
 * - XCUIElementTypeButton (vs android.widget.Button)
 * - XCUIElementTypeCell (vs android.widget.LinearLayout)
 */
public class HomePageIOS extends BasePage implements IHomePage {

    // ═══ LOCATORS ═══
    private final By screenTitle = AppiumBy.accessibilityId("UIKitCatalog");
    private final By tableView = AppiumBy.className("XCUIElementTypeTable");
    private final By cells = AppiumBy.className("XCUIElementTypeCell");

    public HomePageIOS(AppiumDriver driver) {
        super(driver);
    }

    @Override
    public boolean isHomeScreenDisplayed() {
        return isDisplayed(screenTitle);
    }

    @Override
    public String getScreenTitle() {
        return isHomeScreenDisplayed() ? "UIKitCatalog" : "";
    }

    @Override
    public IHomePage navigateToSection(String sectionName) {
        // Use iOS predicate string - much faster than XPath on iOS
        By sectionLocator = AppiumBy.iOSNsPredicateString(
            "type == 'XCUIElementTypeStaticText' AND label == '" + sectionName + "'"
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
        return findElements(cells).size();
    }

    // ═══ iOS-SPECIFIC METHODS ═══

    /**
     * Use iOS class chain for complex element finding.
     * Class chain is iOS's equivalent of a simplified XPath.
     */
    public boolean isSectionVisible(String sectionName) {
        By locator = AppiumBy.iOSClassChain(
            "**/XCUIElementTypeCell[`label == \"" + sectionName + "\"`]"
        );
        return isDisplayed(locator);
    }
}
