package com.example.loyalty_andriod_automation.utils

/**
 * Internal framework diagnostics (onboarding, locators, Appium setup).
 * Hidden by default; enable with JVM flag: -Dtest.verbose=true
 */
object FrameworkLog {

    private val verbose: Boolean
        get() = System.getProperty("test.verbose", "false")
            .equals("true", ignoreCase = true)

    fun debug(message: String) {
        if (verbose) {
            println("[framework] $message")
        }
    }
}
