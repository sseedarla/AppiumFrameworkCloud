package com.framework.pages.interfaces;

/**
 * IAlertPage - Contract for the Alerts/Dialogs screen.
 * Both Android (ApiDemos) and iOS (UIKitCatalog) have alert demonstrations.
 */
public interface IAlertPage {

    /** Trigger a simple alert dialog */
    IAlertPage triggerSimpleAlert();

    /** Get the alert title text */
    String getAlertTitle();

    /** Get the alert message text */
    String getAlertMessage();

    /** Accept (OK/Confirm) the alert */
    IAlertPage acceptAlert();

    /** Dismiss (Cancel) the alert */
    IAlertPage dismissAlert();

    /** Check if an alert is currently displayed */
    boolean isAlertPresent();
}
