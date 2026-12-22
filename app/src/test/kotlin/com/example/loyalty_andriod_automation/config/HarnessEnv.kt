package com.example.loyalty_andriod_automation.config

/**
 * Harness sets `USE_BROWSERSTACK=true` in the pipeline shell step.
 * Tests read this in the forked JVM (see [app/build.gradle.kts] environment passthrough).
 */
object HarnessEnv {

    fun useBrowserStack(): Boolean =
        System.getenv("USE_BROWSERSTACK")?.trim()?.equals("true", ignoreCase = true) == true
}
