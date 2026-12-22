# Android Automation Framework

## Overview

This demo project is a mobile automation framework developed using:

- Kotlin
- Appium
- TestNG
- UiAutomator2
- Page Object Model (POM)

The framework is designed to be scalable, maintainable, and easy for team members to onboard.

---

# Architecture

```text
Test Classes
    ↓
Page Objects
    ↓
BasePage
    ↓
BaseTest
    ↓
DriverFactory
    ↓
Appium Server
    ↓
UiAutomator2 Driver
    ↓
Android Device
```

---

# Project Structure

```text
src/test/kotlin

├── base
│   └── BaseTest.kt
│
├── pages
│   ├── BasePage.kt
│   ├── LoginPage.kt
│   └── AccountPage.kt
│
├── tests
│   ├── SetupValidationTest.kt
│   ├── MarriottLaunchTest.kt
│   └── LoginTest.kt
│
├── utils
│   ├── DriverFactory.kt
│   └── WaitUtils.kt
│
└── config
```

---

# Prerequisites

## Java

```bash
java -version
```

## Android SDK

```bash
adb version
```

## Appium

```bash
appium --version
```

## Node.js

```bash
node -v
npm -v
```

## Verify Device Connection

```bash
adb devices
```

Expected:

```text
List of devices attached
1C021FDEE003LZ    device
```

## BrowserStack (cloud runs)

1. Copy `.env.example` to `.env` and set `BROWSERSTACK_USERNAME` / `BROWSERSTACK_ACCESS_KEY`.
2. Before Gradle: `set -a && source .env && set +a`
3. Run with `-Dbrowserstack.sdk=true` (see **`RUNBOOK.md` §4.6**).

---

# Start Appium

```bash
appium
```

Expected:

```text
Appium REST http interface listener started
```

---

# Run All Tests

```bash
./gradlew clean test
```

---

# Run Specific Test Class

```bash
./gradlew test \
--tests "com.example.loyalty_andriod_automation.tests.LoginTest"
```

---

# Run Specific Test Method

```bash
./gradlew test \
--tests "com.example.loyalty_andriod_automation.tests.LoginTest.loginAndVerifyAccount"
```

---

# Execute From Android Studio

Open:

```text
LoginTest.kt
```

Right Click

```text
Run 'LoginTest'
```

---

# Debug Mode

## Android Studio

1. Open test class
2. Add breakpoint
3. Right Click Test
4. Select

```text
Debug 'LoginTest'
```

## Gradle Debug

```bash
./gradlew test --debug
```

---

# Smoke Test Validation

Purpose:

- Verify Java installation
- Verify Appium connection
- Verify Android device connection
- Verify session creation

Expected Result:

```text
Session Created Successfully
```

---

# Key Components

## DriverFactory

Responsibilities:

- Driver initialization
- Capability configuration
- Device configuration

## BaseTest

Responsibilities:

- Test setup
- Test teardown
- Driver lifecycle

## BasePage

Responsibilities:

- Common UI actions
- Reusable methods

## Page Objects

Responsibilities:

- Encapsulate locators
- Business actions
- UI interactions

---


# Troubleshooting

## Appium Not Running

```bash
curl http://127.0.0.1:4723/status
```

## Device Not Detected

```bash
adb devices
```

Reconnect USB and authorize the device.

## Port Already In Use

```bash
lsof -i :4723
```

Terminate conflicting process:

```bash
kill -9 <PID>
```