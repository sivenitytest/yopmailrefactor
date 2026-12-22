package com.example.loyalty_andriod_automation.utils

import io.qameta.allure.listener.StepLifecycleListener
import io.qameta.allure.model.StepResult

/**
 * Mirrors readable Allure @Step names to the console while the test runs.
 * Skips low-level BasePage noise (raw locators, optional checks).
 */
class AllureConsoleStepListener : StepLifecycleListener {

    override fun beforeStepStart(result: StepResult) {
        val name = result.name?.trim() ?: return
        if (!isReadableStep(name)) {
            return
        }
        StepLog.detail(name)
    }

    private fun isReadableStep(name: String): Boolean {
        val lower = name.lowercase()
        val skipPrefixes = listOf(
            "clicking element:",
            "tapping near top of element:",
            "typing '",
            "checking if element is displayed:",
            "checking optionally if element is displayed:",
        )
        if (skipPrefixes.any { lower.startsWith(it) }) {
            return false
        }
        return true
    }
}
