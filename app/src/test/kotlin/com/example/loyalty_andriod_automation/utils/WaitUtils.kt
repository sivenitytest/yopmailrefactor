package com.example.loyalty_andriod_automation.utils

import com.example.loyalty_andriod_automation.config.Timeouts
import io.appium.java_client.android.AndroidDriver
import org.openqa.selenium.By
import org.openqa.selenium.WebElement
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait
import java.time.Duration

object WaitUtils {

    private fun driverWait(
        driver: AndroidDriver,
        timeoutSeconds: Long
    ): WebDriverWait =
        WebDriverWait(driver, Duration.ofSeconds(timeoutSeconds)).apply {
            pollingEvery(Duration.ofMillis(Timeouts.WAIT_POLL_MS))
        }

    fun isVisibleNow(
        driver: AndroidDriver,
        locator: By
    ): Boolean {
        return try {
            driver.findElements(locator).firstOrNull()?.isDisplayed == true
        } catch (_: Exception) {
            false
        }
    }

    fun isAnyVisibleNow(
        driver: AndroidDriver,
        locators: Collection<By>
    ): Boolean = locators.any { isVisibleNow(driver, it) }

    fun waitForElementVisible(
        driver: AndroidDriver,
        locator: By,
        timeout: Long = Timeouts.DEFAULT
    ): WebElement {
        return driverWait(driver, timeout).until(
            ExpectedConditions.visibilityOfElementLocated(locator)
        )
    }

    fun waitForElementPresent(
        driver: AndroidDriver,
        locator: By,
        timeout: Long = Timeouts.DEFAULT
    ): WebElement {
        return driverWait(driver, timeout).until(
            ExpectedConditions.presenceOfElementLocated(locator)
        )
    }

    fun waitForAnyVisible(
        driver: AndroidDriver,
        locators: List<By>,
        timeout: Long = Timeouts.DEFAULT
    ): WebElement {
        require(locators.isNotEmpty()) { "waitForAnyVisible requires at least one locator" }
        if (locators.size == 1) {
            return waitForElementVisible(driver, locators.first(), timeout)
        }
        return driverWait(driver, timeout).until { d ->
            locators.firstNotNullOfOrNull { locator ->
                try {
                    val element = d.findElement(locator)
                    if (element.isDisplayed) element else null
                } catch (_: Exception) {
                    null
                }
            }
        }
    }

    fun tryWaitForVisible(
        driver: AndroidDriver,
        locator: By,
        timeout: Long = Timeouts.DEFAULT
    ): Boolean {
        return try {
            waitForElementVisible(driver, locator, timeout)
            true
        } catch (_: Exception) {
            false
        }
    }

    fun tryWaitForAnyVisible(
        driver: AndroidDriver,
        locators: List<By>,
        timeout: Long = Timeouts.DEFAULT
    ): Boolean {
        if (locators.isEmpty()) {
            return false
        }
        return try {
            waitForAnyVisible(driver, locators, timeout)
            true
        } catch (_: Exception) {
            false
        }
    }

    /**
     * Optional visibility check: instant probe, then a short explicit wait if needed.
     */
    fun isOptionallyVisible(
        driver: AndroidDriver,
        locator: By,
        timeout: Long = Timeouts.SHORT
    ): Boolean {
        if (isVisibleNow(driver, locator)) {
            return true
        }
        return tryWaitForVisible(driver, locator, timeout)
    }
}
