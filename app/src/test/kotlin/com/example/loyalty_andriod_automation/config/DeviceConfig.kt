package com.example.loyalty_andriod_automation.config

import io.appium.java_client.android.options.UiAutomator2Options

object DeviceConfig {

    fun uiAutomator2Options(): UiAutomator2Options {
        val options = UiAutomator2Options()

        options.setPlatformName("Android")
        options.setAutomationName("UiAutomator2")

        if (!Config.isBrowserStack) {
            options.setAppPackage(Config.appPackage)
            options.setAppActivity(Config.appActivity)
            options.setCapability("appium:appWaitActivity", Config.appWaitActivity)
            options.setCapability("appium:appWaitDuration", Config.appWaitDurationMs)
            options.setAutomationName(Config.automationName)
            options.setUdid(DeviceSession.currentUdid())
            options.setDeviceName(Config.deviceName)
            options.setNoReset(Config.noReset)
            options.setCapability("ignoreHiddenApiPolicyError", Config.ignoreHiddenApiPolicyError)
            DeviceSession.currentSystemPort()?.let { port ->
                options.setCapability("appium:systemPort", port)
            }
        } else {
            options.setCapability("app", Config.browserStackApp)
            options.setCapability("appium:appWaitActivity", Config.appWaitActivity)
            options.setCapability("appium:appWaitDuration", Config.appWaitDurationMs)

            val deviceName = DeviceSession.currentBsDeviceName() ?: Config.browserStackDefaultDeviceName
            val osVersion = DeviceSession.currentBsOsVersion() ?: Config.browserStackDefaultOsVersion
            val sessionName = DeviceSession.currentBsSessionName() ?: Config.browserStackDefaultSessionName

            val bstackOptions = mutableMapOf<String, Any>()
            bstackOptions["osVersion"] = osVersion
            bstackOptions["deviceName"] = deviceName
            bstackOptions["projectName"] = Config.browserStackProjectName
            bstackOptions["buildName"] = Config.browserStackBuildName
            bstackOptions["sessionName"] = sessionName
            bstackOptions["appiumVersion"] = "2.0.1"
            bstackOptions["debug"] = "true"
            bstackOptions["networkLogs"] = "true"

            options.setCapability("bstack:options", bstackOptions)
        }

        return options
    }
}
