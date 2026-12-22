package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.Timeouts
import com.example.loyalty_andriod_automation.utils.WaitUtils
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert

/**
 * Marriott **Change Password** screen (native) after opening the reset link from Yopmail.
 */
class NewPasswordPage(
    driver: AndroidDriver
) : BasePage(driver) {

    private val newPasswordField =
        By.xpath(AppConstants.xpathByResourceId("logged_out_change_password_password_edit_text"))

    private val confirmPasswordField =
        By.xpath(AppConstants.xpathByResourceId("logged_out_change_password_confirm_password_edit_text"))

    private val submitButton =
        By.xpath(AppConstants.xpathByResourceId("logged_out_change_password_submit_button"))

    private val submitButtonInner =
        By.xpath(
            "${AppConstants.xpathByResourceId("logged_out_change_password_submit_button")}" +
                "//android.widget.Button"
        )

    private val changePasswordTitle =
        By.xpath("//*[contains(@text, 'Change Password')]")

    private val successLocators = listOf(
        By.xpath("//*[contains(@text, 'password has been')]"),
        By.xpath("//*[contains(@text, 'Password has been')]"),
        By.xpath("//*[contains(@text, 'successfully')]"),
        By.xpath("//*[contains(@text, 'Sign In')]")
    )

    fun isChangePasswordScreenDisplayed(timeout: Long = Timeouts.BRIEF): Boolean {
        return WaitUtils.tryWaitForVisible(driver, newPasswordField, timeout) ||
            WaitUtils.tryWaitForVisible(driver, changePasswordTitle, timeout)
    }

    @Step("Wait for Marriott Change Password screen")
    fun waitForNewPasswordForm() {
        val visible = waitForAnyVisible(
            listOf(newPasswordField, changePasswordTitle),
            timeout = Timeouts.DEFAULT
        )
        Assert.assertTrue(visible, "Marriott Change Password screen was not displayed")
    }

    @Step("Set new password and submit")
    fun setNewPasswordAndSubmit(
        newPassword: String,
        confirmPassword: String = newPassword
    ) {
        type(newPasswordField, newPassword)
        type(confirmPasswordField, confirmPassword)
        hideKeyboardSafely()
        tapSubmit()
    }

    @Step("Verify password reset completed")
    fun verifyPasswordResetSuccessful() {
        val success = waitForAnyVisible(successLocators, timeout = Timeouts.DEFAULT)
            || !isChangePasswordScreenDisplayed(timeout = Timeouts.PROBE)
        Assert.assertTrue(
            success,
            "Expected confirmation after setting a new password was not displayed"
        )
    }

    private fun tapSubmit() {
        scrollUntilVisible(submitButton)
        if (isDisplayedOptional(submitButtonInner, timeout = Timeouts.PROBE)) {
            click(submitButtonInner)
        } else {
            click(submitButton)
        }
    }
}
