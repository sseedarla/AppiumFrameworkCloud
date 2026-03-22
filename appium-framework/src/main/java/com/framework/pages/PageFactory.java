package com.framework.pages;

import com.framework.base.PlatformType;
import com.framework.pages.android.AlertPageAndroid;
import com.framework.pages.android.HomePageAndroid;
import com.framework.pages.interfaces.IAlertPage;
import com.framework.pages.interfaces.IHomePage;
import com.framework.pages.ios.AlertPageIOS;
import com.framework.pages.ios.HomePageIOS;
import io.appium.java_client.AppiumDriver;

/**
 * PageFactory - Returns the correct page implementation based on platform.
 *
 * ═══ HOW IT WORKS ═══
 *
 * Test calls: IHomePage homePage = PageFactory.getHomePage(driver, "android");
 * Factory returns: new HomePageAndroid(driver);
 *
 * Test calls: IHomePage homePage = PageFactory.getHomePage(driver, "ios");
 * Factory returns: new HomePageIOS(driver);
 *
 * The test class uses the INTERFACE type (IHomePage), so it works
 * identically regardless of which concrete class is behind it.
 *
 * ═══ FOR INTERVIEWS ═══
 *
 * "Our PageFactory uses the Factory Design Pattern to decouple test
 * classes from platform-specific implementations. Tests reference
 * interfaces, and the factory injects the correct implementation
 * at runtime based on the platform parameter from TestNG XML."
 */
public class PageFactory {

    public static IHomePage getHomePage(AppiumDriver driver, String platform) {
        PlatformType type = PlatformType.fromString(platform);
        if (type == PlatformType.IOS) {
            return new HomePageIOS(driver);
        }
        return new HomePageAndroid(driver);
    }

    public static IAlertPage getAlertPage(AppiumDriver driver, String platform) {
        PlatformType type = PlatformType.fromString(platform);
        if (type == PlatformType.IOS) {
            return new AlertPageIOS(driver);
        }
        return new AlertPageAndroid(driver);
    }
}
