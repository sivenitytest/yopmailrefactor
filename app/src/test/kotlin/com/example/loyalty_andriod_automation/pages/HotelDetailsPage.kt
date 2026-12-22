package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.Timeouts
import io.appium.java_client.AppiumBy
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.openqa.selenium.WebElement
import org.testng.Assert

class HotelDetailsPage(driver: AndroidDriver) : BasePage(driver) {

    private val selectRoomResourceId = "hotel_details_footer_select_room_button"
    private val checkAvailabilityResourceId = "hotel_details_footer_continue_button"

    private data class FooterAction(val label: String, val locator: By)

    private val footerActions = listOf(
        FooterAction(
            "Check Availability",
            AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"${AppConstants.resourceId(checkAvailabilityResourceId)}\")"
            )
        ),
        FooterAction(
            "Check Availability",
            By.xpath(
                "//android.widget.Button[@resource-id=\"${AppConstants.resourceId(checkAvailabilityResourceId)}\"]"
            )
        ),
        FooterAction(
            "Check Availability",
            AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"${AppConstants.resourceId(checkAvailabilityResourceId)}\").textContains(\"Availability\")"
            )
        ),
        FooterAction(
            "Select Room",
            AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"${AppConstants.resourceId(selectRoomResourceId)}\")"
            )
        ),
        FooterAction(
            "Select Room",
            By.xpath(
                "//android.widget.Button[@resource-id=\"${AppConstants.resourceId(selectRoomResourceId)}\"]"
            )
        ),
        FooterAction(
            "Select Room",
            AppiumBy.androidUIAutomator(
                "new UiSelector().resourceId(\"${AppConstants.resourceId(selectRoomResourceId)}\").text(\"Select Room\")"
            )
        )

    )

    @Step("Clicking 'Select Room' or 'Check Availability' on hotel details")
    fun clickSelectRoom(): RoomSelectionPage {
        Thread.sleep(800)

        val deadline = System.currentTimeMillis() + (Timeouts.DEFAULT * 1000)
        while (System.currentTimeMillis() < deadline) {
            val action = firstTappableFooterAction()
            if (action != null) {
                println("Hotel details footer: tapping ${action.label}")
                tapFooterButton(action.locator)
                return RoomSelectionPage(driver)
            }
            Thread.sleep(Timeouts.POLL_INTERVAL_MS)
        }

        val message =
            "Hotel details footer not ready: Select Room or Check Availability footer button " +
                "was not tappable within ${Timeouts.DEFAULT}s"
        Assert.fail(message)
        error(message)
    }

    private fun firstTappableFooterAction(): FooterAction? {
        for (action in footerActions) {
            if (!isDisplayedOptional(action.locator, timeout = Timeouts.QUICK)) {
                continue
            }
            try {
                val element = driver.findElement(action.locator)
                if (element.isDisplayed && element.isEnabled) {
                    return action
                }
            } catch (_: Exception) {
            }
        }
        return null
    }

    private fun tapFooterButton(locator: By) {
        val element = driver.findElement(locator)
        gestureTapCenter(element)
        Thread.sleep(500)
    }

    private fun gestureTapCenter(element: WebElement) {
        val rect = element.rect
        driver.executeScript(
            "mobile: clickGesture",
            mapOf(
                "x" to rect.x + rect.width / 2,
                "y" to rect.y + rect.height / 2
            )
        )
    }
}
