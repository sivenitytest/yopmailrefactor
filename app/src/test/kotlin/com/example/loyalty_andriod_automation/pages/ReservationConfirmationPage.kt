package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.Timeouts
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert

class ReservationConfirmationPage(
    driver: AndroidDriver
) : BasePage(driver) {

    private val confirmationHeading =
        By.xpath(
            "//*[contains(@text, \"You're All Set\") or contains(@text, 'You’re All Set') " +
                "or (contains(@text, 'All Set') and contains(@text, 'You'))]"
        )

    private val confirmationNumberLabel =
        By.xpath("//*[contains(@text, 'CONFIRMATION NUMBER')]")

    private val doneButtonLocators = listOf(
        By.xpath(AppConstants.xpathByResourceId("reservation_confirmation_done_button")),
        By.xpath(AppConstants.xpathByResourceId("booking_confirmation_done_button")),
        By.xpath(AppConstants.xpathByResourceId("confirmation_done_button")),
        By.xpath("//*[@text='Done' and contains(@resource-id, 'done')]"),
        By.xpath("//android.widget.Button[@text='Done']"),
        By.xpath("//*[@text='Done' and @clickable='true']")
    )

    @Step("Verifying Reservation Confirmation page is displayed")
    fun verifyReservationConfirmationDisplayed(
        timeoutSeconds: Long = Timeouts.LANDING_PAGE
    ) {
        val headingVisible = isDisplayedOptional(confirmationHeading, timeout = timeoutSeconds)
        val confirmationLabelVisible =
            isDisplayedOptional(confirmationNumberLabel, timeout = Timeouts.BRIEF)

        Assert.assertTrue(
            headingVisible || confirmationLabelVisible,
            "Reservation Confirmation page was not displayed (expected 'You're All Set' or confirmation number)"
        )
    }

    @Step("Tapping Done on Reservation Confirmation page")
    fun tapDone() {
        for (locator in doneButtonLocators) {
            if (scrollUntilVisible(locator, maxSwipes = 6)
                || isDisplayedOptional(locator, timeout = Timeouts.QUICK)
            ) {
                click(locator)
                return
            }
        }
        Assert.fail("Done button was not found on Reservation Confirmation page")
    }

    @Step("Tapping Done and opening Before you go popup")
    fun tapDoneAndOpenBeforeYouGo(): BeforeYouGoPage {
        tapDone()
        val beforeYouGoPage = BeforeYouGoPage(driver)
        beforeYouGoPage.verifyBeforeYouGoPopupDisplayed()
        return beforeYouGoPage
    }
}
