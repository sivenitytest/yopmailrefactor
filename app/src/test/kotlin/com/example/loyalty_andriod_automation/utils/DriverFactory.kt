package com.example.loyalty_andriod_automation.utils

import com.example.loyalty_andriod_automation.config.Config
import com.example.loyalty_andriod_automation.config.DeviceConfig
import io.appium.java_client.android.AndroidDriver
import io.appium.java_client.service.local.AppiumDriverLocalService
import java.net.HttpURLConnection
import java.net.URI

object DriverFactory {

    private var service: AppiumDriverLocalService? = null
    private var usingExternalAppium = false
    private val serviceLock = Any()

    fun startService() {
        synchronized(serviceLock) {
            if (Config.isBrowserStack) {
                FrameworkLog.debug("BrowserStack mode — skipping local Appium startup")
                return
            }
            if (service != null && service!!.isRunning) {
                return
            }
            val configuredUrl = Config.appiumServerUrl
            if (isAppiumReachable(configuredUrl)) {
                usingExternalAppium = true
                FrameworkLog.debug("Using existing Appium server at $configuredUrl")
                return
            }
            usingExternalAppium = false
            service = AppiumDriverLocalService.buildDefaultService()
            service!!.start()
            FrameworkLog.debug("Appium Server started at: ${service!!.url}")
        }
    }

    fun stopService() {
        synchronized(serviceLock) {
            if (Config.isBrowserStack) {
                return
            }
            if (usingExternalAppium) {
                usingExternalAppium = false
                FrameworkLog.debug("Leaving external Appium server running at ${Config.appiumServerUrl}")
                return
            }
            service?.stop()
            service = null
            FrameworkLog.debug("Appium Server stopped")
        }
    }

    private fun isAppiumReachable(serverUrl: String): Boolean {
        return try {
            val base = serverUrl.trimEnd('/')
            val statusUrl = URI("$base/status").toURL()
            val connection = statusUrl.openConnection() as HttpURLConnection
            connection.connectTimeout = 3_000
            connection.readTimeout = 3_000
            connection.requestMethod = "GET"
            connection.inputStream.use { it.readBytes() }
            connection.responseCode in 200..299
        } catch (_: Exception) {
            false
        }
    }

    fun createDriver(): AndroidDriver {
        val options = DeviceConfig.uiAutomator2Options()
        FrameworkLog.debug("Capabilities = $options")

        val url = if (Config.isBrowserStack) {
            FrameworkLog.debug("Connecting to BrowserStack Hub...")
            Config.browserStackHubUrl()
        } else {
            service?.url ?: URI(Config.appiumServerUrl).toURL()
        }

        return AndroidDriver(url, options)
    }
}
