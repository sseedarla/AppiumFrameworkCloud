package com.framework.base;

import com.framework.utils.ConfigReader;
import io.appium.java_client.AppiumDriver;
import io.appium.java_client.android.AndroidDriver;
import io.appium.java_client.android.options.UiAutomator2Options;
import io.appium.java_client.ios.IOSDriver;
import io.appium.java_client.ios.options.XCUITestOptions;
import org.openqa.selenium.MutableCapabilities;

import java.net.MalformedURLException;
import java.net.URL;
import java.time.Duration;
import java.util.HashMap;

/**
 * DriverFactory - Creates and manages Appium driver instances.
 *
 * ═══ HOW IT WORKS ═══
 *
 * ThreadLocal<AppiumDriver>:
 *   Each test thread gets its OWN driver instance stored in ThreadLocal.
 *   This is CRITICAL for parallel execution. Without ThreadLocal, all parallel
 *   threads would share one driver and corrupt each other's sessions.
 *
 * initDriver(platform, executionType):
 *   Called by BaseTest @BeforeMethod. Reads parameters from TestNG XML.
 *   - platform: "android" or "ios"
 *   - executionType: "local", "browserstack", or "saucelabs"
 *
 * Based on these two values, it creates the right driver with the right
 * capabilities pointing to the right server (local Appium, BrowserStack hub,
 * or Sauce Labs hub).
 *
 * ═══ WHY THIS DESIGN ═══
 *
 * The Factory Pattern centralizes driver creation. Tests never create drivers.
 * If you need to change how drivers are created (new capability, new cloud
 * provider), you change ONE class. All tests automatically get the update.
 */
public class DriverFactory {

    // ThreadLocal ensures each parallel test thread has its own driver
    private static final ThreadLocal<AppiumDriver> driver = new ThreadLocal<>();

    /**
     * Get the driver for the current thread.
     */
    public static AppiumDriver getDriver() {
        return driver.get();
    }

    /**
     * Initialize driver based on platform and execution type.
     *
     * @param platform      "android" or "ios"
     * @param executionType "local", "browserstack", or "saucelabs"
     * @param device        optional device name override (for parallel multi-device)
     * @param osVersion     optional OS version override
     */
    public static void initDriver(String platform, String executionType,
                                   String device, String osVersion) {
        AppiumDriver appiumDriver;

        try {
            PlatformType platformType = PlatformType.fromString(platform);

            switch (executionType.toLowerCase()) {
                case "browserstack":
                    appiumDriver = createBrowserStackDriver(platformType, device, osVersion);
                    break;
                case "saucelabs":
                    appiumDriver = createSauceLabsDriver(platformType, device, osVersion);
                    break;
                default: // "local"
                    appiumDriver = createLocalDriver(platformType);
                    break;
            }

            // Set implicit wait (low value - we use explicit waits in page objects)
            appiumDriver.manage().timeouts().implicitlyWait(
                Duration.ofSeconds(ConfigReader.getInt("implicit.wait", 5))
            );

            driver.set(appiumDriver);

        } catch (Exception e) {
            throw new RuntimeException("Failed to initialize driver: " + e.getMessage(), e);
        }
    }

    /**
     * Quit the driver and remove from ThreadLocal.
     * MUST call remove() to prevent memory leaks in parallel execution.
     */
    public static void quitDriver() {
        if (driver.get() != null) {
            driver.get().quit();
            driver.remove();
        }
    }

    // ═══════════════════════════════════════════════════════════
    // LOCAL DRIVER CREATION
    // ═══════════════════════════════════════════════════════════

    private static AppiumDriver createLocalDriver(PlatformType platform) throws MalformedURLException {
        URL serverUrl = new URL(ConfigReader.get("appium.server.url", "http://127.0.0.1:4723"));

        if (platform == PlatformType.ANDROID) {
            return createLocalAndroidDriver(serverUrl);
        } else {
            return createLocalIOSDriver(serverUrl);
        }
    }

    private static AndroidDriver createLocalAndroidDriver(URL serverUrl) {
        UiAutomator2Options options = new UiAutomator2Options();
        options.setPlatformName("Android");
        options.setDeviceName(ConfigReader.get("android.device.name", "emulator-5554"));
        options.setAutomationName(ConfigReader.get("android.automation.name", "UiAutomator2"));
        options.setApp(System.getProperty("user.dir") + "/" + ConfigReader.get("android.app.path"));
        options.setAppPackage(ConfigReader.get("android.app.package"));
        options.setAppActivity(ConfigReader.get("android.app.activity"));
        options.setNoReset(ConfigReader.getBoolean("android.no.reset", true));
        options.setNewCommandTimeout(Duration.ofSeconds(
            ConfigReader.getInt("new.command.timeout", 300)
        ));

        // System port for UiAutomator2 communication (unique per parallel device)
        int systemPort = ConfigReader.getInt("android.system.port", 8200);
        options.setCapability("appium:systemPort", systemPort);

        return new AndroidDriver(serverUrl, options);
    }

    private static IOSDriver createLocalIOSDriver(URL serverUrl) {
        XCUITestOptions options = new XCUITestOptions();
        options.setPlatformName("iOS");
        options.setDeviceName(ConfigReader.get("ios.device.name", "iPhone 15 Pro"));
        options.setPlatformVersion(ConfigReader.get("ios.platform.version", "17.0"));
        options.setAutomationName(ConfigReader.get("ios.automation.name", "XCUITest"));
        options.setApp(System.getProperty("user.dir") + "/" + ConfigReader.get("ios.app.path"));
        options.setNoReset(ConfigReader.getBoolean("ios.no.reset", true));
        options.setNewCommandTimeout(Duration.ofSeconds(
            ConfigReader.getInt("new.command.timeout", 300)
        ));

        // WDA port (unique per parallel iOS device)
        int wdaPort = ConfigReader.getInt("ios.wda.local.port", 8100);
        options.setCapability("appium:wdaLocalPort", wdaPort);

        return new IOSDriver(serverUrl, options);
    }

    // ═══════════════════════════════════════════════════════════
    // BROWSERSTACK DRIVER CREATION
    // ═══════════════════════════════════════════════════════════

    private static AppiumDriver createBrowserStackDriver(PlatformType platform,
                                                          String device, String osVersion) throws MalformedURLException {
        URL hubUrl = new URL(ConfigReader.get("browserstack.hub.url"));

        // BrowserStack-specific options
        HashMap<String, Object> bstackOptions = new HashMap<>();
        bstackOptions.put("userName", ConfigReader.get("browserstack.username"));
        bstackOptions.put("accessKey", ConfigReader.get("browserstack.access.key"));
        bstackOptions.put("projectName", ConfigReader.get("browserstack.project.name"));
        bstackOptions.put("buildName", ConfigReader.get("browserstack.build.name", "Local-Build"));
        bstackOptions.put("video", ConfigReader.getBoolean("browserstack.video", true));
        bstackOptions.put("networkLogs", ConfigReader.getBoolean("browserstack.network.logs", true));
        bstackOptions.put("debug", ConfigReader.getBoolean("browserstack.debug", true));

        if (platform == PlatformType.ANDROID) {
            UiAutomator2Options options = new UiAutomator2Options();
            options.setPlatformName("Android");

            // Use parameter override or config default
            String deviceName = (device != null && !device.isEmpty()) ? device
                : ConfigReader.get("browserstack.android.device");
            String os = (osVersion != null && !osVersion.isEmpty()) ? osVersion
                : ConfigReader.get("browserstack.android.os.version");

            bstackOptions.put("deviceName", deviceName);
            bstackOptions.put("osVersion", os);
            bstackOptions.put("sessionName", "Android - " + deviceName);

            options.setCapability("bstack:options", bstackOptions);
            options.setCapability("app", ConfigReader.get("browserstack.app"));

            return new AndroidDriver(hubUrl, options);
        } else {
            XCUITestOptions options = new XCUITestOptions();
            options.setPlatformName("iOS");

            String deviceName = (device != null && !device.isEmpty()) ? device
                : ConfigReader.get("browserstack.ios.device");
            String os = (osVersion != null && !osVersion.isEmpty()) ? osVersion
                : ConfigReader.get("browserstack.ios.os.version");

            bstackOptions.put("deviceName", deviceName);
            bstackOptions.put("osVersion", os);
            bstackOptions.put("sessionName", "iOS - " + deviceName);

            options.setCapability("bstack:options", bstackOptions);
            options.setCapability("app", ConfigReader.get("browserstack.app"));

            return new IOSDriver(hubUrl, options);
        }
    }

    // ═══════════════════════════════════════════════════════════
    // SAUCE LABS DRIVER CREATION
    // ═══════════════════════════════════════════════════════════

    private static AppiumDriver createSauceLabsDriver(PlatformType platform,
                                                       String device, String osVersion) throws MalformedURLException {
        URL hubUrl = new URL(ConfigReader.get("sauce.hub.url"));

        MutableCapabilities sauceOptions = new MutableCapabilities();
        sauceOptions.setCapability("username", ConfigReader.get("sauce.username"));
        sauceOptions.setCapability("accessKey", ConfigReader.get("sauce.access.key"));
        sauceOptions.setCapability("build", ConfigReader.get("sauce.build.name", "Local-Build"));
        sauceOptions.setCapability("appiumVersion", "2.0");

        if (platform == PlatformType.ANDROID) {
            UiAutomator2Options options = new UiAutomator2Options();
            options.setPlatformName("Android");

            String deviceName = (device != null && !device.isEmpty()) ? device
                : ConfigReader.get("sauce.android.device");
            String os = (osVersion != null && !osVersion.isEmpty()) ? osVersion
                : ConfigReader.get("sauce.android.os.version");

            options.setCapability("appium:deviceName", deviceName);
            options.setCapability("appium:platformVersion", os);
            options.setCapability("appium:app", ConfigReader.get("sauce.app"));
            options.setCapability("sauce:options", sauceOptions);

            sauceOptions.setCapability("name", "Android - " + deviceName);

            return new AndroidDriver(hubUrl, options);
        } else {
            XCUITestOptions options = new XCUITestOptions();
            options.setPlatformName("iOS");

            String deviceName = (device != null && !device.isEmpty()) ? device
                : ConfigReader.get("sauce.ios.device");
            String os = (osVersion != null && !osVersion.isEmpty()) ? osVersion
                : ConfigReader.get("sauce.ios.os.version");

            options.setCapability("appium:deviceName", deviceName);
            options.setCapability("appium:platformVersion", os);
            options.setCapability("appium:app", ConfigReader.get("sauce.app"));
            options.setCapability("sauce:options", sauceOptions);

            sauceOptions.setCapability("name", "iOS - " + deviceName);

            return new IOSDriver(hubUrl, options);
        }
    }
}
