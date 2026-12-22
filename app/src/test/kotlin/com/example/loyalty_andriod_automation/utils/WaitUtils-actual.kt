package com.example.loyalty_andriod_automation.utils

import com.example.loyalty_andriod_automation.config.Timeouts
import io.appium.java_client.android.AndroidDriver
import org.openqa.selenium.By
import org.openqa.selenium.WebElement
import org.openqa.selenium.support.ui.ExpectedConditions
import org.openqa.selenium.support.ui.WebDriverWait
import java.time.Duration

object `WaitUtils-actual` {

    fun waitForElementVisible(
        driver: AndroidDriver,
        locator: By,
        timeout: Long = Timeouts.DEFAULT
    ): WebElement {

        return WebDriverWait(
            driver,
            Duration.ofSeconds(timeout)
        ).until(
            ExpectedConditions.visibilityOfElementLocated(locator)
        )
    }

    fun waitForElementPresent(
        driver: AndroidDriver,
        locator: By,
        timeout: Long = Timeouts.DEFAULT
    ): WebElement {
        return WebDriverWait(
            driver,
            Duration.ofSeconds(timeout)
        ).until(
            ExpectedConditions.presenceOfElementLocated(locator)
        )
    }
}