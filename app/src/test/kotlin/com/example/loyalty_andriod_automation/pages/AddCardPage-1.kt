package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.Timeouts
import io.appium.java_client.AppiumBy
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert

class `AddCardPage-1`(
    driver: AndroidDriver
) : BasePage(driver) {

    private val addCardPageTitle =
        By.xpath("//*[contains(@text, 'Add a card') or contains(@text, 'Add a Card')]")

    private val cardNumberField = AppiumBy.androidUIAutomator(
        "new UiSelector().className(\"android.widget.EditText\").instance(0)"
    )

    private val nameOnCardField = AppiumBy.androidUIAutomator(
        "new UiSelector().className(\"android.widget.EditText\").instance(1)"
    )

    private val expirationField = editTextInstance(2)

    private val cvvField = editTextInstance(3)

    private val zipPostalField = editTextInstance(4)

    private val doneButton = AppiumBy.androidUIAutomator("new UiSelector().text(\"Done\")")
    private val doneButtonUiAutomatorInstance = AppiumBy.androidUIAutomator(
        "new UiSelector().className(\"android.widget.Button\").instance(2)"
    )

    private fun editTextInstance(index: Int) = AppiumBy.androidUIAutomator(
        "new UiSelector().className(\"android.widget.EditText\").instance($index)"
    )

    @Step("Verifying 'Add a card' page is displayed")
    fun verifyAddCardPageDisplayed() {
        Assert.assertTrue(
            isDisplayedOptional(addCardPageTitle, timeout = Timeouts.DEFAULT)
                || isDisplayedOptional(cardNumberField, timeout = Timeouts.DEFAULT),
            "'Add a card' page is not displayed"
        )
    }

    @Step("Filling payment card details and tapping Done")
    fun fillCardDetails(
        cardNumber: String,
        nameOnCard: String,
        expiration: String,
        cvv: String,
        zipPostalCode: String
    ) {
        type(cardNumberField, cardNumber)
        type(nameOnCardField, nameOnCard)
        typeWithoutClear(expirationField, expirationDigitsOnly(expiration))
        typeWithoutClear(cvvField, cvv)
        typeWithoutClear(zipPostalField, zipPostalCode)

        try {
            click(doneButton)
        } catch (_: Exception) {
            click(doneButtonUiAutomatorInstance)
        }
    }

    private fun expirationDigitsOnly(expiration: String): String =
        expiration.filter { it.isDigit() }
}
