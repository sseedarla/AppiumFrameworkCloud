package com.framework.pages.interfaces;

/**
 * IHomePage - Interface (CONTRACT) for the Home/Main screen.
 *
 * ═══ WHY AN INTERFACE? ═══
 *
 * The interface defines WHAT actions are possible on this screen
 * WITHOUT specifying HOW they are done. Android and iOS have
 * different locators and sometimes different interaction patterns.
 *
 * The test class references this interface type:
 *   IHomePage homePage = PageFactory.getHomePage(driver, platform);
 *
 * At runtime, it gets either HomePageAndroid or HomePageIOS,
 * but the test does not know or care which one. This is POLYMORPHISM.
 *
 * ═══ FOR INTERVIEWS ═══
 *
 * "We use interfaces as contracts between test classes and page objects.
 * The interface guarantees that both Android and iOS implementations
 * provide the same set of user actions. Tests are written against the
 * interface, making them completely platform-agnostic."
 */
public interface IHomePage {

    /** Check if the home screen is loaded and visible */
    boolean isHomeScreenDisplayed();

    /** Get the title/header text of the home screen */
    String getScreenTitle();

    /** Navigate to a specific section/category by name */
    IHomePage navigateToSection(String sectionName);

    /** Scroll down to find more content */
    IHomePage scrollDown();

    /** Get the count of visible list items */
    int getListItemCount();
}
