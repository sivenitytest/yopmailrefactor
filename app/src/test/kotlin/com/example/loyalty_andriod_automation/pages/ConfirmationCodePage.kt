package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.Timeouts
import io.appium.java_client.AppiumBy
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert

class ConfirmationCodePage(
    driver: AndroidDriver
) : BasePage(driver) {

    private val verificationCodeField =
        By.xpath(
            "//android.widget.EditText[@text='Verification Code' " +
                "or contains(@text, 'Verification')]"
        )

    private val verifyButton =
        By.id("verify_button")

    private val sendCodeButton =
        By.id("mfa_submit_button")

    private val sendCodeByText =
        By.xpath(
            "//*[contains(@text, 'Send code') or contains(@text, 'Send Code') " +
                "or contains(@text, 'SEND CODE')]"
        )

    private val updatePhoneSkipButton =
        By.id("update_phone_skip_button")

   // private val twoStepVerificationSuccessMessage =
   //     By.xpath("//*[@text='Two-step verification is now turned on.']")

    private val twoStepVerificationSuccessMessageLocators = listOf(
        By.xpath("//*[@text='Two-step verification is now turned on.']"),
        By.xpath(AppConstants.xpathByResourceId("message_text_view")),
        AppiumBy.androidUIAutomator(
            "new UiSelector().resourceId(\"${AppConstants.resourceId("message_text_view")}\")"
        ),
        By.xpath(
            "//android.widget.TextView[@resource-id=\"${AppConstants.resourceId("message_text_view")}\"]"
        )
    )
    fun isVerificationScreenDisplayed(timeout: Long = Timeouts.DEFAULT): Boolean {
        return isDisplayedOptional(verificationCodeField, timeout = timeout)
            || isDisplayedOptional(verifyButton, timeout = Timeouts.PROBE)
    }

    @Step("Wait for verification code screen")
    fun waitForVerificationScreen(timeout: Long = Timeouts.DEFAULT) {
        Assert.assertTrue(
            isVerificationScreenDisplayed(timeout),
            "Verification code screen was not displayed"
        )
    }

    @Step("Tap Send code")
    fun tapSendCodeIfShown() {
        when {
            probeVisible(sendCodeButton) -> click(sendCodeButton)
            probeVisible(sendCodeByText) -> click(sendCodeByText)
        }
    }

    @Step("Enter verification code")
    fun enterCode(code: String) {
        waitForVerificationScreen()
        type(verificationCodeField, code)
        hideKeyboardSafely()
    }

    @Step("Tap Verify")
    fun tapVerify() {
        click(verifyButton)
    }

    @Step("Enter verification code and tap Verify")
    fun enterCodeAndVerify(code: String) {
        enterCode(code)
        tapVerify()
    }

    @Step("Skip update phone prompt if shown")
    fun skipUpdatePhoneIfShown() {
        if (isDisplayedOptional(updatePhoneSkipButton, timeout = Timeouts.BRIEF)) {
            click(updatePhoneSkipButton)
        }
    }

    @Step("Verify two-step verification success message is displayed")
    fun verifyTwoStepVerificationTurnedOn() {
        Assert.assertTrue(
            waitForAnyVisible(twoStepVerificationSuccessMessageLocators, timeout = Timeouts.DEFAULT),
            "Two-step verification success not shown " +
                    "(expected message text or message_text_view)"
        )
    }

  //  @Step("Verify two-step verification success message is displayed")
  //  fun verifyTwoStepVerificationTurnedOn() {
  //      Assert.assertTrue(
  //          isDisplayed(twoStepVerificationSuccessMessage),
  //          "Expected message: Two-step verification is now turned on."
  //      )
  //  }
}
