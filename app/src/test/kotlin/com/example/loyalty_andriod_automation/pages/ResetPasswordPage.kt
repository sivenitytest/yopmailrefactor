package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.Timeouts
import com.example.loyalty_andriod_automation.utils.WaitUtils
import io.appium.java_client.AppiumBy
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.openqa.selenium.WebElement
import org.testng.Assert


class ResetPasswordPage(
    driver: AndroidDriver
) : BasePage(driver) {
    // --- Locators: Sign In → Need Help Signing In ---
    private val needHelpSigningInLink =
        By.xpath(AppConstants.xpathByResourceId("sign_in_need_help_list_link_view"))
    private val needHelpSigningInByContentDesc =
        By.xpath("//*[contains(@content-desc, 'Need Help Signing In')]")
    private val needHelpSigningInByText =
        By.xpath("//*[contains(@text, 'Need Help Signing In')]")
    private val needHelpSigningInLocators =
        listOf(needHelpSigningInLink, needHelpSigningInByContentDesc, needHelpSigningInByText)
    // --- Locators: Help menu → Reset Password / Forgot Password ---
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
    // --- Locators: Reset password request form ---
    private val emailOrMemberNumberLocators = listOf(
        By.xpath("//android.widget.EditText[@text='Email or Member Number']"),
        AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.EditText\").instance(0)"
        ),
        By.xpath(
            "//android.view.View[contains(@resource-id, 'username_input')]/android.widget.EditText"
        )
    )
    private val firstNameLocators = listOf(
        By.xpath("//android.widget.EditText[@text='First Name']"),
        AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.EditText\").instance(1)"
        ),
        By.xpath(
            "//android.view.View[contains(@resource-id, 'first_name_input')]/android.widget.EditText"
        )
    )
    private val lastNameLocators = listOf(
        By.id("reset_password_last_name_edit_text"),
        By.xpath(AppConstants.xpathByResourceId("reset_password_last_name_edit_text")),
        AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.EditText\").instance(2)"
        ),
        By.xpath(
            "//android.view.View[contains(@resource-id, 'last_name_input')]/android.widget.EditText"
        )
    )
    // --- Locators: Submit (request form) ---
    private val submitButton =
        By.xpath(
            "//android.view.View[contains(@resource-id, 'reset_password_submit')]/android.widget.Button"
        )
    private val submitButtonLocators = listOf(
        By.xpath(
            "//android.view.View[contains(@resource-id, 'submit_button')]/android.widget.Button"
        ),
        By.xpath("//android.view.View[contains(@resource-id, 'submit_button')]"),
        AppiumBy.androidUIAutomator(
            "new UiSelector().resourceIdMatches(\".*${AppConstants.resourceIdSuffix("submit_button")}\")"
        ),
        AppiumBy.androidUIAutomator(
            "new UiSelector().className(\"android.widget.Button\").instance(2)"
        ),
        AppiumBy.androidUIAutomator("new UiSelector().text(\"Submit\")"),
        submitButton,
        By.xpath(AppConstants.xpathByResourceId("reset_password_submit_button")),
        By.xpath("//*[@text='Submit']"),
        By.xpath("//*[contains(@content-desc, 'Submit')]"),
        By.xpath("//android.widget.Button[contains(@text, 'Submit')]")
    )
    // --- Locators: Post-submit confirmation (email sent) ---
    private val resetPasswordSuccessLocators = listOf(
        By.xpath("//*[contains(@text, 'check your email')]"),
        By.xpath("//*[contains(@text, 'Check your email')]"),
        By.xpath("//*[contains(@text, 'email has been sent')]"),
        By.xpath("//*[contains(@text, 'Email has been sent')]"),
        By.xpath("//*[contains(@text, 'reset link')]"),
        By.xpath("//*[contains(@text, 'Reset link')]")
    )
    // --- Flow step 1: Open reset form (Need Help → Reset/Forgot → assert form) ---
    @Step("Open reset password form from Sign In")
    fun openResetPasswordForm() {
        tapNeedHelpSigningIn()
        tapResetPassword()
        Assert.assertTrue(
            waitForAnyVisible(emailOrMemberNumberLocators, timeout = Timeouts.DEFAULT),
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
    private fun requireEmailOrMemberNumberField(): By {
        waitForAnyVisible(emailOrMemberNumberLocators, timeout = Timeouts.DEFAULT)
        return firstProbeVisible(emailOrMemberNumberLocators)
            ?: throw AssertionError(
                "Email or Member Number field was not found (hint, EditText instance(0), or username_input)"
            )
    }

    private fun requireFirstNameField(): By {
        waitForAnyVisible(firstNameLocators, timeout = Timeouts.DEFAULT)
        return firstProbeVisible(firstNameLocators)
            ?: throw AssertionError(
                "First Name field was not found (hint, EditText instance(1), or first_name_input)"
            )
    }

    private fun requireLastNameField(): By {
        waitForAnyVisible(lastNameLocators, timeout = Timeouts.DEFAULT)
        return firstProbeVisible(lastNameLocators)
            ?: throw AssertionError(
                "Last Name field was not found (reset_password_last_name_edit_text, EditText instance(2), or last_name_input)"
            )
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
    // --- Flow step 2: Fill request form and submit ---
    @Step("Fill reset password form and tap Submit")
    fun fillResetPasswordForm(
        email: String,
        firstName: String,
        lastName: String
    ) {
        type(requireEmailOrMemberNumberField(), email)
        type(requireFirstNameField(), firstName)
        type(requireLastNameField(), lastName)
        finishLastNameEntry()
        tapSubmit()
    }
    @Step("Tap Submit on reset password form")
    fun tapSubmit() {
        requireResetPasswordFormOpen()
        var locator = resolveSubmitButton()
        if (locator == null) {
            dismissKeyboardForResetForm()
            requireResetPasswordFormOpen()
            locator = resolveSubmitButton()
        }
        val submitLocator = locator
            ?: throw AssertionError(
                "Submit button was not found on reset password form " +
                    "(form may have closed back to Sign In — check keyboard dismiss)"
            )
        tapSubmitButton(submitLocator)
    }

    private fun requireResetPasswordFormOpen() {
        if (isResetPasswordFormVisible()) {
            return
        }
        throw AssertionError(
            "Reset password form is not open (likely returned to Sign In after keyboard dismiss)"
        )
    }

    private fun isResetPasswordFormVisible(): Boolean =
        waitForAnyVisible(emailOrMemberNumberLocators, timeout = Timeouts.QUICK) ||
            waitForAnyVisible(firstNameLocators, timeout = Timeouts.QUICK)

    /**
     * [hideKeyboard] / BACK often closes the reset-password sheet and returns to Sign In.
     */
    private fun dismissKeyboardForResetForm() {
        val strategies = listOf(
            mapOf("strategy" to "tapOutside"),
            mapOf("strategy" to "pressKey", "key" to "Done"),
            mapOf("strategy" to "swipeDown")
        )
        for (params in strategies) {
            try {
                driver.executeScript("mobile: hideKeyboard", params)
                Thread.sleep(400)
                if (isResetPasswordFormVisible()) {
                    return
                }
            } catch (_: Exception) {
            }
        }
    }

    private fun finishLastNameEntry() {
        try {
            driver.executeScript(
                "mobile: performEditorAction",
                mapOf("action" to "done")
            )
        } catch (_: Exception) {
        }
        Thread.sleep(400)
        requireResetPasswordFormOpen()
    }

    private fun resolveSubmitButton(): By? {
        pollFirstProbeVisible(submitButtonLocators, timeoutSeconds = Timeouts.DEFAULT)
            ?.let { return it }

        if (!isResetPasswordFormVisible()) {
            return null
        }

        repeat(4) {
            firstVisibleSubmitLocator()?.let { return it }
            if (!isResetPasswordFormVisible()) {
                return null
            }
            scrollResetPasswordFormDown()
            Thread.sleep(Timeouts.POLL_INTERVAL_MS)
        }
        return firstVisibleSubmitLocator()
    }

    private fun firstVisibleSubmitLocator(): By? {
        for (locator in submitButtonLocators) {
            if (!isDisplayedOptional(locator, timeout = Timeouts.QUICK)) {
                continue
            }
            try {
                val element = driver.findElement(locator)
                if (element.isDisplayed && element.isEnabled) {
                    return locator
                }
            } catch (_: Exception) {
            }
        }
        return null
    }

    private fun scrollResetPasswordFormDown() {
        val size = driver.manage().window().size
        driver.executeScript(
            "mobile: scrollGesture",
            mapOf(
                "left" to (size.width * 0.1).toInt(),
                "top" to (size.height * 0.45).toInt(),
                "width" to (size.width * 0.8).toInt(),
                "height" to (size.height * 0.4).toInt(),
                "direction" to "down",
                "percent" to 0.55
            )
        )
    }

    private fun tapSubmitButton(locator: By) {
        val element: WebElement = try {
            driver.findElement(locator)
        } catch (_: Exception) {
            WaitUtils.waitForElementVisible(driver, locator, Timeouts.QUICK)
        }
        try {
            element.click()
        } catch (_: Exception) {
            val rect = element.rect
            driver.executeScript(
                "mobile: clickGesture",
                mapOf(
                    "x" to rect.x + rect.width / 2,
                    "y" to rect.y + rect.height / 2
                )
            )
        }
        Thread.sleep(500)
    }
    // --- Flow step 3: Verify reset email request was sent ---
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