# Appium Cross-Platform Mobile Test Framework

Production-grade Appium test automation framework for **Android** (ApiDemos) and **iOS** (UIKitCatalog) with parallel execution, BrowserStack/Sauce Labs integration, and CI/CD pipelines.

## Quick Start

### Prerequisites
- Java JDK 17+
- Maven 3.9+
- Node.js 18+ (for Appium server)
- Appium 2.x (`npm install -g appium`)
- UiAutomator2 driver (`appium driver install uiautomator2`)
- XCUITest driver (`appium driver install xcuitest`) — macOS only
- Android SDK with emulator (for Android tests)
- Xcode with Simulator (for iOS tests, macOS only)

### Run Android Tests (Local)
```bash
# Start Appium server
appium

# In another terminal:
mvn clean test -DsuiteXmlFile=src/test/resources/testng-android.xml
```

### Run iOS Tests (Local, macOS only)
```bash
mvn clean test -DsuiteXmlFile=src/test/resources/testng-ios.xml
```

### Run Parallel Android + iOS
```bash
mvn clean test -DsuiteXmlFile=src/test/resources/testng-parallel.xml
```

### Run on BrowserStack
```bash
export BROWSERSTACK_USERNAME=your_username
export BROWSERSTACK_ACCESS_KEY=your_key

# Upload app first
curl -u "$BROWSERSTACK_USERNAME:$BROWSERSTACK_ACCESS_KEY" \
  -X POST "https://api-cloud.browserstack.com/app-automate/upload" \
  -F "file=@src/test/resources/apps/ApiDemos-debug.apk" \
  -F "custom_id=ApiDemos"

# Set the returned app URL
export BROWSERSTACK_APP_URL=bs://your_app_hash

# Run tests
mvn clean test -DsuiteXmlFile=src/test/resources/testng-browserstack.xml
```

### Run Smoke Tests Only
```bash
mvn clean test -Psmoke
```

## Project Structure
```
src/
├── main/java/com/framework/
│   ├── base/                    ← Driver management & test lifecycle
│   │   ├── BaseTest.java        ← Parent of all tests (@Before/@After)
│   │   ├── DriverFactory.java   ← Creates drivers (local/cloud) with ThreadLocal
│   │   └── PlatformType.java    ← ANDROID/IOS enum
│   ├── pages/                   ← Page Object Model
│   │   ├── BasePage.java        ← Abstract class: tap, type, scroll, wait
│   │   ├── PageFactory.java     ← Returns correct page for platform
│   │   ├── interfaces/          ← Contracts (what actions exist)
│   │   │   ├── IHomePage.java
│   │   │   └── IAlertPage.java
│   │   ├── android/             ← Android implementations
│   │   │   ├── HomePageAndroid.java
│   │   │   └── AlertPageAndroid.java
│   │   └── ios/                 ← iOS implementations
│   │       ├── HomePageIOS.java
│   │       └── AlertPageIOS.java
│   ├── utils/                   ← Utilities
│   │   ├── ConfigReader.java    ← Properties + env var resolution
│   │   ├── ScreenshotUtils.java ← Screenshot on failure
│   │   └── ExtentReportManager.java
│   └── listeners/               ← TestNG lifecycle hooks
│       ├── TestListener.java    ← Report + screenshot on failure
│       └── RetryAnalyzer.java   ← Auto-retry failed tests (max 2)
└── test/
    ├── java/com/framework/tests/
    │   ├── HomeTest.java        ← Cross-platform home screen tests
    │   └── AlertTest.java       ← Cross-platform alert tests
    └── resources/
        ├── config/config.properties  ← All configuration
        ├── testng-android.xml        ← Android only
        ├── testng-ios.xml            ← iOS only
        ├── testng-parallel.xml       ← Both platforms parallel
        ├── testng-browserstack.xml   ← BrowserStack 4-device parallel
        ├── testng-saucelabs.xml      ← Sauce Labs
        ├── testng-smoke.xml          ← Smoke group only
        └── apps/                     ← App binaries
            ├── ApiDemos-debug.apk
            └── UIKitCatalog-iphonesimulator_app.zip
```

## Maven Profiles
| Profile | Command | Suite |
|---------|---------|-------|
| Android | `mvn test -Pandroid` | testng-android.xml |
| iOS | `mvn test -Pios` | testng-ios.xml |
| Parallel | `mvn test -Pparallel` | testng-parallel.xml |
| Smoke | `mvn test -Psmoke` | testng-smoke.xml |
| BrowserStack | `mvn test -Pbrowserstack` | testng-browserstack.xml |
| Sauce Labs | `mvn test -Psaucelabs` | testng-saucelabs.xml |

## Reports
After test execution, open: `target/extent-report.html`
