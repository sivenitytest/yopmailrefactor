package com.example.loyalty_andriod_automation.pages

import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By

class RoomSelectionPage(driver: AndroidDriver) : BasePage(driver) {

    private val viewRatesButton = By.id("list_item_room_list_view_rates_button")

    @Step("Clicking 'View Rates' button")
    fun clickViewRates(): RateSelectionPage {
        repeat(5) {
            if (isDisplayedOptional(viewRatesButton, timeout = 2)) {
                return@repeat
            }
            try {
                driver.executeScript(
                    "mobile: scrollGesture",
                    mapOf(
                        "left" to 100,
                        "top" to 600,
                        "width" to 800,
                        "height" to 1000,
                        "direction" to "down",
                        "percent" to 0.8
                    )
                )
            } catch (_: Exception) {}
        }

        click(viewRatesButton)
        return RateSelectionPage(driver)
    }
}
