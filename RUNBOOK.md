# Android Automation Framework — Team Runbook

> **Word version:** [`RUNBOOK.docx`](RUNBOOK.docx) (same content). Regenerate after editing this file:  
> `python3 scripts/md_to_docx.py`

This runbook explains how to set up the environment, run tests, and navigate the codebase. It reflects the **DigitalQE Android Demo** implementation under `app/src/test/kotlin/com/example/loyalty_andriod_automation/`.

---

## 1. What this framework does

| Goal | How |
|------|-----|
| Automate the Marriott loyalty Android app | Appium **UiAutomator2** via `AndroidDriver` |
| Keep tests maintainable | **Page Object Model** + shared **helpers** |
| Run locally or in the cloud | `Config.isBrowserStack` + `DeviceConfig` |
| Report and debug | TestNG console, **Allure** steps, failure screenshots |

**High-level flow**

```text
Test class → Page / Helper → BasePage → BaseTest → DriverFactory → Appium → Device
```

---

## 2. Prerequisites

Install and verify before your first run:

| Tool | Check |
|------|--------|
| Java 21 (project toolchain) | `java -version` |
| Android SDK / platform tools | `adb version` |
| Device or emulator | `adb devices` (state must be `device`) |
| Appium 2.x | `appium --version` |
| Node.js (for Appium) | `node -v` |

**App on device:** Install the APK matching `app.package` in `config.properties` (local runs). BrowserStack uses the uploaded `bs://` app id instead.

**Optional — BrowserStack:** App Automate credentials via environment variables. Copy **`.env.example`** → **`.env`**, set `BROWSERSTACK_USERNAME` and `BROWSERSTACK_ACCESS_KEY`, then `set -a && source .env && set +a` before Gradle (see §4.6). Do **not** commit `.env` or keys in source code.

---

## 3. First-time setup

1. Clone the repo and open in **Android Studio** (Gradle module `:app`).
2. Edit **`app/src/test/resources/config.properties`**:
   - `device.udid` — match `adb devices` (e.g. `emulator-5554`).
   - `app.package`, `app.activity`, `app.waitActivity` — match your installed build.
3. Edit **`app/src/test/resources/testdata.properties`** for login/join data (or override via env; see §5).
4. **BrowserStack only:** `cp .env.example .env`, add your username and access key, then before each cloud run: `set -a && source .env && set +a`.
5. Start Appium (if not relying on auto-start from `BaseTest`):

   ```bash
   appium
   ```

6. Smoke check (session only; does not extend `BaseTest`):

   ```bash
   ./gradlew :app:test --tests "com.example.loyalty_andriod_automation.tests.SetupValidationTest"
   ```

   Expect log line: `SUCCESS: Appium session created`.

---

## 4. How to run tests

All commands are from the **repository root**. Tests live in the `:app` module.

`:app:test` is configured to **always execute** (not skip as UP-TO-DATE after a previous success). Use the same Gradle command every time.

### 4.1 Run all tests (default TestNG discovery)

```bash
./gradlew :app:test
```

### 4.2 Run one test class

```bash
./gradlew :app:test \
  --tests "com.example.loyalty_andriod_automation.tests.LoginTest"
```

### 4.3 Run one test method

```bash
./gradlew :app:test \
  --tests "com.example.loyalty_andriod_automation.tests.LoginTest.loginAndVerifyAccountTab"
```

### 4.4 Run by TestNG suite XML

Suites are under `app/src/test/resources/`. Pass the path **relative to the `app` module**:

```bash
./gradlew :app:test -Psuite=src/test/resources/testng.xml
```

| Suite file | Purpose |
|------------|---------|
| `testng.xml` | Sanity (`sanity` group) + regression (`regression` group) classes |
| `testng-parallel.xml` | Same `LoginTest` on two emulators with different `deviceUdid` + `systemPort` |
| `testng-parallel-login.xml` | Parallel login-focused variant (same pattern as parallel suite) |
| `testng-parallel-browserstack.xml` | Same test on multiple BrowserStack devices in parallel |

**Example — sanity + regression from `testng.xml`:**

```bash
./gradlew :app:test -Psuite=src/test/resources/testng.xml
```

**Example — two local emulators in parallel:**

```bash
./gradlew :app:test -Psuite=src/test/resources/testng-parallel-login.xml
```

Update `deviceUdid` and `systemPort` in the XML to match your `adb devices` output. Each parallel device **must** have a unique `systemPort` (e.g. `8200`, `8201`).

### 4.5 Run by TestNG group (without suite file)

```bash
./gradlew :app:test -Pgroups=sanity
```

```bash
./gradlew :app:test -Pgroups=regression
```

Groups in code today:

| Group | Example tests |
|-------|----------------|
| `sanity` | `LoginTest`, `JoinTest` |
| `regression` | `JoinTest`, `Login_Account_Promotionoffers_Test`, `Book_Room_Test` |

### 4.6 BrowserStack

1. **Credentials** (required for cloud runs):
   - Copy `.env.example` to `.env` in the repo root.
   - Set `BROWSERSTACK_USERNAME` and `BROWSERSTACK_ACCESS_KEY` (from [BrowserStack Account](https://www.browserstack.com/accounts/settings)).
   - Load into your shell before Gradle:

     ```bash
     set -a && source .env && set +a
     ```

   - In **CI / Harness**, inject the same variable names as pipeline secrets (no `.env` file on the agent).
2. Set `browserstack.sdk=true` (system property).
3. Ensure `browserstack.app` and device defaults in `config.properties` are correct.
4. Optional SDK matrix: committed **`browserstack.yml`** (no secrets); see **`browserstack.yml.example`**.
5. Use a BrowserStack suite or default capabilities from `DeviceConfig`.

**Single-device style (Gradle + SDK flag):**

```bash
set -a && source .env && set +a
./gradlew :app:test -Dbrowserstack.sdk=true \
  --tests "com.example.loyalty_andriod_automation.tests.LoginTest"
```

**Parallel devices (parameters in XML):**

```bash
set -a && source .env && set +a
./gradlew :app:test \
  -Psuite=src/test/resources/testng-parallel-browserstack.xml \
  -Dbrowserstack.sdk=true
```

`BaseTest` reads `bsDeviceName`, `bsOsVersion`, and `bsSessionName` from TestNG XML and passes them to `DeviceSession` → `DeviceConfig` → `bstack:options`.

### 4.7 Android Studio

1. Open a class under `app/src/test/kotlin/.../tests/` (e.g. `LoginTest.kt`).
2. Right-click → **Run** or **Debug** `LoginTest`.
3. Ensure `config.properties` UDID matches the selected emulator/device.

---

## 5. Configuration overrides

**File:** `app/src/test/kotlin/.../config/Config.kt`

Loads `config.properties` and `testdata.properties`. Resolution order for any key:

1. JVM: `-Ddevice.udid=emulator-5554`
2. Environment: `DEVICE_UDID=emulator-5554` (dots → underscores, uppercase)
3. Property file value
4. Default (if defined) or error

**Examples:**

```bash
./gradlew :app:test -Ddevice.udid=emulator-5556 \
  --tests "com.example.loyalty_andriod_automation.tests.LoginTest"
```

```bash
export DEVICE_UDID=RZGL61V92MZ
./gradlew :app:test --tests "com.example.loyalty_andriod_automation.tests.LoginTest"
```

**Important keys** (`config.properties`):

| Key | Used for |
|-----|----------|
| `appium.server.url` | Local/external Appium URL (default `http://127.0.0.1:4723`) |
| `device.udid` | Default device when XML does not override |
| `app.package` / `app.activity` | Local launch and locators (`AppConstants.resourceId`) |
| `browserstack.app.package` | Package id when on BrowserStack (may differ from local TST build) |
| `browserstack.*` | Cloud app id, project, build, default device/OS/session name |
| `BROWSERSTACK_USERNAME` | App Automate user (from `.env` or CI secret); aliases: `BROWSERSTACK_USER`, `-Dbrowserstack.username` |
| `BROWSERSTACK_ACCESS_KEY` | App Automate key (from `.env` or CI secret); aliases: `BROWSERSTACK_KEY`, `-Dbrowserstack.accessKey` |

**Test data:** `testdata.properties` keys such as `login.email`, `login.password` are read via `TestData.kt` (which calls `Config.get(...)`).

---

## 6. Test lifecycle (what happens on each run)

**File:** `app/src/test/kotlin/.../base/BaseTest.kt`

| Phase | Behavior |
|-------|----------|
| `@BeforeSuite` | `DriverFactory.startService()` — skips on BrowserStack; reuses external Appium if `/status` is reachable |
| `@BeforeMethod` | Applies `DeviceSession` from TestNG params → `DriverFactory.createDriver()` → unlock → `activateApp` |
| `@AfterMethod` | On failure: Allure screenshot + file screenshot → `terminateApp` → `driver.quit()` → `DeviceSession.clear()` |
| `@AfterSuite` | Stops locally started Appium only |

**File:** `app/src/test/kotlin/.../utils/DriverFactory.kt`

- Builds capabilities via `DeviceConfig.uiAutomator2Options()`.
- Local: Appium URL from started service or `Config.appiumServerUrl`.
- BrowserStack: connects to BrowserStack hub when `browserstack.sdk=true`, using `Config.browserStackHubUrl()` (credentials from env).

**File:** `app/src/test/kotlin/.../config/DeviceConfig.kt`

- **Local:** package, activity, UDID, device name, `noReset`, optional `appium:systemPort`.
- **BrowserStack:** `app` capability + `bstack:options` (device, OS, project, build, session, logs).

**File:** `app/src/test/kotlin/.../config/DeviceSession.kt`

- Thread-local overrides for parallel runs (local UDID/port or BrowserStack device/session per thread).

---

## 7. Code map — files and responsibilities

Paths are under `app/src/test/kotlin/com/example/loyalty_andriod_automation/` unless noted.

### 7.1 Config & constants

| File | Purpose |
|------|---------|
| `config/Config.kt` | Central config loader; `isBrowserStack`, app/device/Appium/BrowserStack properties |
| `config/DeviceConfig.kt` | Builds `UiAutomator2Options` for local vs BrowserStack |
| `config/DeviceSession.kt` | Per-thread device/BrowserStack overrides for parallel XML |
| `config/Timeouts.kt` | Shared wait timeouts (login, landing, account, etc.) |
| `config/AppConstants.kt` | `appPackage`, activities, `resourceId()` helper, common UI text |
| `resources/config.properties` | Environment, app caps, BrowserStack defaults |
| `resources/testdata.properties` | Login/join test data |
| `browserstack.yml` (repo root) | BrowserStack SDK / platform matrix (no secrets; credentials in `.env` / CI) |
| `.env.example` | Template for local `BROWSERSTACK_*` vars (copy to gitignored `.env`) |

### 7.2 Core test infrastructure

| File | Purpose |
|------|---------|
| `base/BaseTest.kt` | Suite/method hooks, driver lifecycle, failure screenshots |
| `utils/DriverFactory.kt` | Start/stop Appium, create `AndroidDriver` |
| `utils/WaitUtils.kt` | Explicit waits for elements |
| `utils/ScreenshotUtils.kt` | Saves PNGs to `app/build/screenshots/` on failure |
| `utils/TestReportListener.kt` | TestNG listener; prints end-of-run summary table |
| `utils/DeviceUtils.kt` | Device-related helpers (if used by pages/tests) |

### 7.3 Pages (screen objects)

Extend `pages/BasePage.kt` — common `click`, `type`, `isDisplayed` with waits and Allure `@Step`.

| File | Typical responsibility |
|------|-------------------------|
| `pages/BasePage.kt` | Shared UI actions and waits |
| `pages/LoginPage.kt` | Sign-in flow, credentials, submit |
| `pages/LandingPage.kt` | Post-login home; tab navigation (Book, Account, etc.) |
| `pages/AccountPage.kt` | Account screen, promotions |
| `pages/JoinPage.kt` | Join Bonvoy flow |
| `pages/SearchPage.kt` | Book tab: location, dates, search |
| `pages/HotelDetailsPage.kt` | Hotel selection |
| `pages/RateSelectionPage.kt` | Rate selection |
| `pages/RoomSelectionPage.kt` | Room selection |
| `pages/ReviewReservationPage.kt` | Review reservation step |
| `pages/HomeSignInLocators.kt` | Locators for home/sign-in |

### 7.4 Helpers & test data

| File | Purpose |
|------|---------|
| `helpers/LoginHelper.kt` | Reusable login with Allure steps; default creds from `TestData.Login` |
| `testdata/TestData.kt` | Typed access to `login.*` and `join.*` properties; `Join.newUser()` for unique emails |

**Example from implementation — thin test using helper + pages (`tests/LoginTest.kt`):**

- `LoginHelper.login(driver)` → `LandingPage`
- `landingPage.tapAccountTab()` → `AccountPage.verifyAccountScreen()` → `openPromotionsOffers()`

### 7.5 Test classes

| File | Group | What it covers |
|------|-------|----------------|
| `tests/SetupValidationTest.kt` | — | Creates driver only; validates Appium/session (no `BaseTest`) |
| `tests/LoginTest.kt` | `sanity` | Login → Account → Promotions |
| `tests/JoinTest.kt` | `sanity`, `regression` | Join flow |
| `tests/Login_Account_Promotionoffers_Test.kt` | `regression` | Account / promotions |
| `tests/Book_Room_Test.kt` | `regression` | E2E book flow (search → dates → hotel → room → review) |

### 7.6 Build

| File | Purpose |
|------|---------|
| `app/build.gradle.kts` | TestNG, Appium client, Allure, BrowserStack SDK; `suite` and `groups` Gradle properties |
| `settings.gradle.kts` | Project name; includes `:app` module |

---

## 8. Adding a new automated scenario

1. **Locators & actions** — Add or extend a class in `pages/` (use `AppConstants.resourceId("view_id")` where applicable).
2. **Reusable flow** — Optional method in `helpers/` with `@Step` for Allure (see `LoginHelper.kt`).
3. **Data** — Add keys to `testdata.properties`; expose via `TestData` if reused.
4. **Test** — New class in `tests/` extending `BaseTest`, annotate with `@Test(groups = [...])`.
5. **Suite** — Register the class in `testng.xml` or a dedicated suite XML if needed.

**Pattern to follow (`Book_Room_Test.kt`):**

- `LoginHelper.login(driver)` once.
- Chain page methods with clear `println` steps for live demos and logs.
- Use `groups = ["regression"]` for long E2E flows.

---

## 9. Reports, logs, and artifacts

| Output | Location / tool |
|--------|------------------|
| Console | Gradle `testLogging` shows passed/skipped/failed |
| Summary table | `TestReportListener` at end of suite |
| Failure screenshots (disk) | `app/build/screenshots/` (`ScreenshotUtils.kt`) |
| Failure screenshots (Allure) | `BaseTest.saveScreenshot()` → `app/allure-results/` |
| Allure report | Generate with Allure CLI from `app/allure-results` (install Allure locally if needed) |

**Allure steps:** Methods annotated with `@Step` in `BasePage`, `LoginHelper`, and pages appear as steps in the report.

---

## 10. Troubleshooting

| Symptom | What to check |
|---------|----------------|
| Connection refused on 4723 | Start Appium or set `appium.server.url`; `curl http://127.0.0.1:4723/status` |
| Session not created | UDID in `config.properties` vs `adb devices`; app installed; correct `app.package` |
| Wrong app / activity | `app.activity`, `app.waitActivity`, `app.waitDurationMs` in `config.properties` |
| Parallel local failures | Unique `systemPort` per device in suite XML; both emulators booted |
| Login fails | `testdata.properties` or env overrides; staging vs TST package on BrowserStack |
| Hidden API / policy errors | `device.ignoreHiddenApiPolicyError=true` (local caps in `DeviceConfig`) |
| Port in use | `lsof -i :4723` or conflicting `systemPort` values |

**Debug in IDE:** Breakpoint in a page `click()` or in `LoginHelper.login()`, then **Debug** the test class.

---

## 11. Security & hygiene

- Store **BrowserStack** username/access key only in **`.env`** (local, gitignored) or **CI/Harness secrets** — never in `DriverFactory.kt`, `browserstack.yml`, or committed properties.
- If keys were ever committed to git, **rotate** them in the BrowserStack account settings.
- Treat **`testdata.properties`** as sensitive; avoid committing real production credentials.
- Prefer env vars (`LOGIN_EMAIL`, etc. map via `Config` naming) for CI pipelines.

---

## 12. Quick reference card

```bash
# Device check
adb devices

# Appium
appium

# Smoke session
./gradlew :app:test --tests "...SetupValidationTest"

# Sanity login
./gradlew :app:test --tests "...LoginTest"

# Full suite XML
./gradlew :app:test -Psuite=src/test/resources/testng.xml

# Sanity group
./gradlew :app:test -Pgroups=sanity

# BrowserStack (after: set -a && source .env && set +a)
./gradlew :app:test -Dbrowserstack.sdk=true --tests "...LoginTest"

# Parallel BrowserStack
./gradlew :app:test -Psuite=src/test/resources/testng-parallel-browserstack.xml -Dbrowserstack.sdk=true
```

---

## 13. Related documentation

- **`Readme.md`** — Shorter overview, architecture diagram, and basic Gradle commands.

For questions about locators or flows, start from the **test class** → **helper** → **page** chain for that scenario.
