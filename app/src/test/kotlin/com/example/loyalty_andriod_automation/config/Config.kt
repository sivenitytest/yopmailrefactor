package com.example.loyalty_andriod_automation.config

import java.net.URI
import java.net.URL
import java.util.Properties

/**
 * Loads framework settings from classpath properties files.
 *
 * Override any key at runtime with a JVM system property or environment variable:
 *   -Ddevice.udid=emulator-5554
 *   DEVICE_UDID=emulator-5554
 */
object Config {

    private val props = Properties()

    init {
        load("config.properties")
        load("testdata.properties")
    }

    private fun load(resourceName: String) {
        val stream = Config::class.java.classLoader.getResourceAsStream(resourceName)
            ?: error("Missing test resource: $resourceName (expected under src/test/resources/)")
        stream.use { props.load(it) }
    }

    fun get(key: String, default: String? = null): String {
        val envKey = key.uppercase().replace('.', '_')
        return firstNonBlank(
            System.getProperty(key),
            System.getenv(envKey),
            props.getProperty(key),
            default
        ) ?: error("Missing config value: $key")
    }

    fun getLong(key: String, default: Long): Long = get(key, default.toString()).toLong()

    fun getBoolean(key: String, default: Boolean): Boolean =
        get(key, default.toString()).toBooleanStrict()

    /**
     * Local runs: false unless `-Dbrowserstack.sdk=true` or `BROWSERSTACK_SDK=true`.
     * Harness / CI: set `USE_BROWSERSTACK=true` (and BrowserStack secrets as env) — no Gradle `-D` flags needed.
     */
    val isBrowserStack: Boolean
        get() = HarnessEnv.useBrowserStack()
            || envFlagTrue("BROWSERSTACK_SDK")
            || try {
                getBoolean("browserstack.sdk", false)
            } catch (_: Exception) {
                false
            }

    val appiumServerUrl: String get() = get("appium.server.url", "http://127.0.0.1:4723")

    val platformName: String get() = get("device.platformName", "Android")
    val automationName: String get() = get("device.automationName", "UiAutomator2")
    val udid: String get() = get("device.udid")
    val deviceName: String get() = get("device.name", "Android Device")
    val noReset: Boolean get() = getBoolean("device.noReset", true)
    val ignoreHiddenApiPolicyError: Boolean get() =
        getBoolean("device.ignoreHiddenApiPolicyError", true)

    val appPackage: String
        get() = if (isBrowserStack) {
            firstNonBlank(
                System.getProperty("browserstack.app.package"),
                System.getenv("BROWSERSTACK_APP_PACKAGE"),
                props.getProperty("browserstack.app.package"),
                props.getProperty("app.package"),
            ) ?: error("Missing config value: app.package (or browserstack.app.package for BrowserStack)")
        } else {
            get("app.package")
        }
    val appActivity: String get() = get("app.activity")
    val appWaitActivity: String get() = get("app.waitActivity")
    val appWaitDurationMs: Long get() = getLong("app.waitDurationMs", 60_000)
    val mainActivity: String get() = get("app.mainActivity")

    val browserStackApp: String
        get() = firstNonBlank(
            System.getenv("BROWSERSTACK_APP"),
            System.getenv("BROWSERSTACK_APP_ID"),
            System.getProperty("browserstack.app"),
            props.getProperty("browserstack.app"),
        ) ?: "bs://465b4923b323cc8bb03c792fdd65ca89d565793b"

    val browserStackProjectName: String
        get() = get("browserstack.projectName", "DigitalQE Android Demo")

    val browserStackBuildName: String
        get() = get("browserstack.buildName", "Test BrowserStack Smoke")

    val browserStackDefaultDeviceName: String
        get() = firstNonBlank(
            System.getenv("BROWSERSTACK_DEVICE_NAME"),
            System.getenv("BROWSERSTACK_DEVICENAME"),
            System.getProperty("browserstack.deviceName"),
            props.getProperty("browserstack.deviceName"),
        ) ?: "Google Pixel 8 Pro"

    val browserStackDefaultOsVersion: String
        get() = firstNonBlank(
            System.getenv("BROWSERSTACK_OS_VERSION"),
            System.getenv("BROWSERSTACK_OSVERSION"),
            System.getProperty("browserstack.osVersion"),
            props.getProperty("browserstack.osVersion"),
        ) ?: "14.0"

    val browserStackDefaultSessionName: String
        get() = get("browserstack.sessionName", "Login Test Session")

    /** BrowserStack App Automate username (never commit; use `.env` or CI secrets). */
    val browserStackUsername: String
        get() = firstNonBlank(
            System.getProperty("browserstack.username"),
            System.getenv("BROWSERSTACK_USERNAME"),
            System.getenv("BROWSERSTACK_USER"),
            props.getProperty("browserstack.username"),
        ) ?: ""

    /** BrowserStack App Automate access key (never commit; use `.env` or CI secrets). */
    val browserStackAccessKey: String
        get() = firstNonBlank(
            System.getProperty("browserstack.accessKey"),
            System.getenv("BROWSERSTACK_ACCESS_KEY"),
            System.getenv("BROWSERSTACK_KEY"),
            props.getProperty("browserstack.accessKey"),
        ) ?: ""

    private val browserStackHubHost: String
        get() = get("browserstack.hub.host", "hub-cloud.browserstack.com")

    fun browserStackHubUrl(): URL {
        val username = browserStackUsername
        val accessKey = browserStackAccessKey
        if (username.isBlank() || accessKey.isBlank()) {
            error(
                "Missing BrowserStack credentials. Set BROWSERSTACK_USERNAME and BROWSERSTACK_ACCESS_KEY " +
                    "(copy .env.example to .env, fill values, then: set -a && source .env && set +a). " +
                    "See RUNBOOK.md §4.6."
            )
        }
        return URI("https", "$username:$accessKey", browserStackHubHost, -1, "/wd/hub", null, null)
            .toURL()
    }

    private fun envFlagTrue(name: String): Boolean =
        System.getenv(name)?.trim()?.equals("true", ignoreCase = true) == true

    private fun firstNonBlank(vararg values: String?): String? =
        values.firstOrNull { !it.isNullOrBlank() }?.trim()
}
