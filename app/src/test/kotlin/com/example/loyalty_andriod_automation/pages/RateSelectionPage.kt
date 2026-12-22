package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.Timeouts
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert

class RateSelectionPage(driver: AndroidDriver) : BasePage(driver) {

    private val flexibleRateTitle =
        By.xpath("//*[normalize-space(@text)='Flexible Rate']")

    /** Select on the rate card titled "Flexible Rate" (not "Member Rate Flexible"). */
    private val flexibleRateSelectButton = By.xpath(
        "//*[normalize-space(@text)='Flexible Rate']" +
            "/ancestor::*[.//*[@text='Select' or contains(@resource-id, 'rate_list_select_rate_button')]][1]" +
            "//*[@text='Select' or contains(@resource-id, 'rate_list_select_rate_button')]"
    )

    private val rateListHeader =
        By.xpath("//*[contains(@text, 'Rate') or contains(@resource-id, 'rate_list')]")

    @Step("Verifying Rate List (RLM) page is displayed")
    fun verifyRateListPageDisplayed() {
        Assert.assertTrue(
            isDisplayedOptional(rateListHeader, timeout = Timeouts.DEFAULT)
                || isDisplayedOptional(flexibleRateTitle, timeout = Timeouts.DEFAULT)
                || isDisplayedOptional(flexibleRateSelectButton, timeout = Timeouts.DEFAULT),
            "Rate List (RLM) page was not displayed"
        )
    }

    @Step("Selecting Flexible Rate and tapping Select")
    fun selectFlexibleRate(): ReviewReservationPage {
        verifyRateListPageDisplayed()
        scrollUntilVisible(flexibleRateSelectButton, maxSwipes = 8)
        Assert.assertTrue(
            isDisplayedOptional(flexibleRateSelectButton, timeout = Timeouts.BRIEF),
            "Select button for 'Flexible Rate' was not found on the rate list"
        )
        click(flexibleRateSelectButton)
        return ReviewReservationPage(driver)
    }

    @Step("Clicking Select for Flexible Rate")
    fun clickSelectRate(): ReviewReservationPage = selectFlexibleRate()
}
