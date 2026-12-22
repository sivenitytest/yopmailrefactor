package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.Timeouts
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert

class `ResetPasswordPage-actual`(
    driver: AndroidDriver
) : BasePage(driver) {

    private val needHelpSigningInLink =
        By.xpath(AppConstants.xpathByResourceId("sign_in_need_help_list_link_view"))

    private val needHelpSigningInByContentDesc =
        By.xpath("//*[contains(@content-desc, 'Need Help Signing In')]")

    private val needHelpSigningInByText =
        By.xpath("//*[contains(@text, 'Need Help Signing In')]")

    private val needHelpSigningInLocators =
        listOf(needHelpSigningInLink, needHelpSigningInByContentDesc, needHelpSigningInByText)

    private val resetPasswordItem =
        By.xpath(AppConstants.xpathByResourceId("need_help_reset_password_item"))

    private val forgotPasswordOption =
        By.xpath("//android.view.View[@content-desc='Forgot Password?']")

    private val forgotPasswordByContentDesc =
        By.xpath("//*[contains(@content-desc, 'Forgot Password')]")

    private val forgotPasswordByText =
        By.xpath("//*[contains(@text, 'Forgot Password')]")

    private val resetPasswordByText =
        By.xpath("//*[contains(@text, 'Reset Password')]")

    private val resetOrForgotPasswordLocators = listOf(
        resetPasswordItem,
        forgotPasswordOption,
        forgotPasswordByContentDesc,
        forgotPasswordByText,
        resetPasswordByText
    )

    private val emailOrMemberNumberField =
        By.xpath("//android.widget.EditText[@text='Email or Member Number']")

    private val firstNameField =
        By.xpath("//android.widget.EditText[@text='First Name']")

    private val lastNameField =
        By.id("reset_password_last_name_edit_text")

    private val submitButton =
        By.xpath(
            "//android.view.View[contains(@resource-id, 'reset_password_submit')]/android.widget.Button"
        )

    private val submitButtonLocators = listOf(
        submitButton,
        By.xpath(AppConstants.xpathByResourceId("reset_password_submit_button")),
        By.xpath("//*[@text='Submit']"),
        By.xpath("//*[contains(@content-desc, 'Submit')]"),
        By.xpath("//android.widget.Button[contains(@text, 'Submit')]")
    )

    private val resetPasswordSuccessLocators = listOf(
        By.xpath("//*[contains(@text, 'check your email')]"),
        By.xpath("//*[contains(@text, 'Check your email')]"),
        By.xpath("//*[contains(@text, 'email has been sent')]"),
        By.xpath("//*[contains(@text, 'Email has been sent')]"),
        By.xpath("//*[contains(@text, 'reset link')]"),
        By.xpath("//*[contains(@text, 'Reset link')]")
    )

    @Step("Open reset password form from Sign In")
    fun openResetPasswordForm() {
        tapNeedHelpSigningIn()
        tapResetPassword()
        Assert.assertTrue(
            isDisplayedOptional(emailOrMemberNumberField, timeout = Timeouts.DEFAULT),
            "Reset password form (Email or Member Number) was not displayed"
        )
    }

    @Step("Tap Need Help Signing In")
    fun tapNeedHelpSigningIn() {
        hideKeyboardSafely()
        val locator = scrollToNeedHelpLink()
            ?: throw AssertionError(
                "Need Help Signing In link was not found on the login screen (after scroll)"
            )
        click(locator)
    }

    private fun scrollToNeedHelpLink(maxSwipes: Int = 8): By? {
        repeat(maxSwipes) {
            firstProbeVisible(needHelpSigningInLocators)?.let { return it }
            scrollSignInScreenDown()
            Thread.sleep(Timeouts.POLL_INTERVAL_MS)
        }
        return firstProbeVisible(needHelpSigningInLocators)
    }

    private fun scrollSignInScreenDown() {
        val size = driver.manage().window().size
        driver.executeScript(
            "mobile: scrollGesture",
            mapOf(
                "left" to (size.width * 0.1).toInt(),
                "top" to (size.height * 0.3).toInt(),
                "width" to (size.width * 0.8).toInt(),
                "height" to (size.height * 0.5).toInt(),
                "direction" to "down",
                "percent" to 0.75
            )
        )
    }

    @Step("Tap Reset Password or Forgot Password")
    fun tapResetPassword() {
        waitForAnyVisible(resetOrForgotPasswordLocators, timeout = Timeouts.BRIEF)
        val locator = scrollToResetOrForgotPasswordOption()
            ?: throw AssertionError(
                "Reset Password / Forgot Password option was not found on the help screen"
            )
        click(locator)
    }

    private fun scrollToResetOrForgotPasswordOption(maxSwipes: Int = 6): By? {
        repeat(maxSwipes) {
            firstProbeVisible(resetOrForgotPasswordLocators)?.let { return it }
            scrollHelpMenuDown()
            Thread.sleep(Timeouts.POLL_INTERVAL_MS)
        }
        return firstProbeVisible(resetOrForgotPasswordLocators)
    }

    private fun scrollHelpMenuDown() {
        val size = driver.manage().window().size
        driver.executeScript(
            "mobile: scrollGesture",
            mapOf(
                "left" to (size.width * 0.1).toInt(),
                "top" to (size.height * 0.2).toInt(),
                "width" to (size.width * 0.8).toInt(),
                "height" to (size.height * 0.6).toInt(),
                "direction" to "down",
                "percent" to 0.6
            )
        )
    }

    @Step("Fill reset password form and tap Submit")
    fun fillResetPasswordForm(
        email: String,
        firstName: String,
        lastName: String
    ) {
        type(emailOrMemberNumberField, email)
        type(firstNameField, firstName)
        type(lastNameField, lastName)
        tapSubmit()
    }

    @Step("Tap Submit on reset password form")
    fun tapSubmit() {
        hideKeyboardSafely()
        val locator = scrollToSubmitButton()
            ?: throw AssertionError("Submit button was not found on reset password form")
        scrollUntilVisible(locator)
        click(locator)
    }

    private fun scrollToSubmitButton(maxSwipes: Int = 8): By? {
        repeat(maxSwipes) {
            firstProbeVisible(submitButtonLocators)?.let { return it }
            scrollSignInScreenDown()
            Thread.sleep(Timeouts.POLL_INTERVAL_MS)
        }
        return firstProbeVisible(submitButtonLocators)
    }

    @Step("Verify reset password request was submitted")
    fun verifyResetPasswordRequestSubmitted() {
        val submitted = waitForAnyVisible(resetPasswordSuccessLocators, timeout = Timeouts.DEFAULT)
            || !waitForAnyVisible(submitButtonLocators, timeout = Timeouts.BRIEF)
        Assert.assertTrue(
            submitted,
            "Reset password submit did not complete (no confirmation and Submit still visible)"
        )
    }
}
