package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.Timeouts
import com.example.loyalty_andriod_automation.utils.WaitUtils
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By

open class   BasePage(
    val driver: AndroidDriver
) {

    @Step("Tapping near top of element: {locator}")
    fun clickNearTopOfElement(locator: By) {
        val element = WaitUtils.waitForElementVisible(driver, locator)
        val rect = element.rect
        val x = rect.x + rect.width / 2
        val y = rect.y + minOf(24, maxOf(1, rect.height / 10))
        driver.executeScript(
            "mobile: clickGesture",
            mapOf(
                "x" to x,
                "y" to y
            )
        )
    }

    @Step("Clicking element: {locator}")
    fun click(locator: By) {
        WaitUtils
            .waitForElementVisible(driver, locator)
            .click()
    }

    @Step("Typing '{text}' into element: {locator}")
    fun type(
        locator: By,
        text: String
    ) {
        typeIntoField(locator, text, clearBeforeType = true)
    }

    @Step("Typing '{text}' into element (no clear): {locator}")
    fun typeWithoutClear(
        locator: By,
        text: String
    ) {
        typeIntoField(locator, text, clearBeforeType = false)
    }

    private fun typeIntoField(
        locator: By,
        text: String,
        clearBeforeType: Boolean
    ) {
        val element = WaitUtils.waitForElementVisible(driver, locator)
        element.click()
        if (clearBeforeType) {
            try {
                element.clear()
            } catch (_: Exception) {
            }
        }
        element.sendKeys(text)
    }

    fun hideKeyboardSafely() {
        try {
            driver.hideKeyboard()
        } catch (_: Exception) {
        }
    }

    fun isVisibleNow(locator: By): Boolean =
        WaitUtils.isVisibleNow(driver, locator)

    fun isAnyVisibleNow(locators: Collection<By>): Boolean =
        WaitUtils.isAnyVisibleNow(driver, locators)

    fun waitForAnyVisible(
        locators: List<By>,
        timeout: Long = Timeouts.DEFAULT
    ): Boolean =
        WaitUtils.tryWaitForAnyVisible(driver, locators, timeout)

    fun scrollUntilVisible(
        locator: By,
        maxSwipes: Int = 6
    ): Boolean {
        if (isVisibleNow(locator) || isDisplayedOptional(locator, timeout = Timeouts.PROBE)) {
            return true
        }

        hideKeyboardSafely()

        val size = driver.manage().window().size
        val scrollArea = mapOf(
            "left" to (size.width * 0.1).toInt(),
            "top" to (size.height * 0.25).toInt(),
            "width" to (size.width * 0.8).toInt(),
            "height" to (size.height * 0.5).toInt(),
            "direction" to "down",
            "percent" to 0.55
        )

        repeat(maxSwipes) {
            if (isVisibleNow(locator) || isDisplayedOptional(locator, timeout = Timeouts.PROBE)) {
                return true
            }
            try {
                driver.executeScript("mobile: scrollGesture", scrollArea)
            } catch (_: Exception) {
            }
        }

        return isVisibleNow(locator) || isDisplayedOptional(locator, timeout = Timeouts.PROBE)
    }

    @Step("Checking if element is displayed: {locator}")
    fun isDisplayed(locator: By): Boolean {
        return WaitUtils
            .waitForElementVisible(
                driver,
                locator
            )
            .isDisplayed
    }

    @Step("Checking optionally if element is displayed: {locator}")
    fun isDisplayedOptional(
        locator: By,
        timeout: Long = Timeouts.PROBE
    ): Boolean {
        return WaitUtils.isOptionallyVisible(driver, locator, timeout)
    }

    /** Instant check, then up to [Timeouts.PROBE] for short UI transitions. */
    protected fun probeVisible(locator: By): Boolean {
        return isVisibleNow(locator) || isDisplayedOptional(locator, timeout = Timeouts.PROBE)
    }

    protected fun firstProbeVisible(locators: Collection<By>): By? {
        return locators.firstOrNull { probeVisible(it) }
    }

    protected fun clickIfProbeVisible(locator: By): Boolean {
        if (!probeVisible(locator)) {
            return false
        }
        click(locator)
        return true
    }

    protected fun pollFirstProbeVisible(
        locators: List<By>,
        timeoutSeconds: Long = Timeouts.NUDGE_ACTIVE_WAIT
    ): By? {
        val deadline = System.currentTimeMillis() + (timeoutSeconds * 1000)
        while (System.currentTimeMillis() < deadline) {
            firstProbeVisible(locators)?.let { return it }
            Thread.sleep(Timeouts.POLL_INTERVAL_MS)
        }
        return null
    }
}