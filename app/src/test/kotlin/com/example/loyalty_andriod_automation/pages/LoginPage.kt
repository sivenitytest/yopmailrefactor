package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.Timeouts
import com.example.loyalty_andriod_automation.utils.FrameworkLog
import io.appium.java_client.android.AndroidDriver
import org.openqa.selenium.By
import io.qameta.allure.Step
import org.testng.Assert

class LoginPage(
    driver: AndroidDriver
) : BasePage(driver) {

    private val signInButton =
        By.xpath("//*[contains(@resource-id, 'sign_in_dialog_signin_button')]")

    private val emailField =
        By.xpath("//*[contains(@resource-id, 'sign_in_email_edit_text')]")

    private val passwordField =
        By.xpath("//*[contains(@resource-id, 'sign_in_password_edit_text')]")

    @Step("Preparing for login")
    fun prepareForLogin() {
        LandingPage(driver).prepareSignedOutHome()
    }

    fun isSignedOutHomeDisplayed(): Boolean {
        return probeVisible(HomeSignInLocators.anySignInToTap)
            || firstProbeVisible(HomeSignInLocators.homepageSignInButtons) != null
    }

    @Step("Entering email: {email}")
    fun enterEmail(email: String) {
        type(emailField, email)
    }

    @Step("Entering password")
    fun enterPassword(password: String) {
        type(passwordField, password)
    }

    @Step("Tapping Sign In button")
    fun tapSignIn() {
        try {
            driver.hideKeyboard()
        } catch (_: Exception) {
        }
        click(signInButton)
        LandingPage(driver).waitForLandingPage(timeoutSeconds = Timeouts.LOGIN_HOME_SIGN_IN)
    }

    @Step("Opening login screen if needed")
    fun openLoginScreenIfNeeded() {
        if (probeVisible(emailField)) {
            return
        }
        tapHomepageSignIn()
        Assert.assertTrue(
            isDisplayedOptional(emailField, timeout = Timeouts.BRIEF),
            "Login screen did not open after tapping Sign In (within ${Timeouts.LOGIN_HOME_SIGN_IN}s)"
        )
    }

    @Step("Opening login screen immediately upon launch")
    fun openLoginScreenImmediately() {
        if (probeVisible(emailField)) {
            return
        }
        val deadline = System.currentTimeMillis() + 8000L
        while (System.currentTimeMillis() < deadline) {
            val locator = firstProbeVisible(HomeSignInLocators.homepageSignInButtons)
            if (locator != null) {
                FrameworkLog.debug("Tapping Sign In immediately: $locator")
                click(locator)
                if (isDisplayedOptional(emailField, timeout = Timeouts.BRIEF)) {
                    return
                }
            }
            Thread.sleep(200L)
        }
        Assert.assertTrue(
            isDisplayedOptional(emailField, timeout = Timeouts.BRIEF),
            "Login screen did not open after tapping Sign In on launch"
        )
    }

    @Step("Tapping homepage Sign In button")
    fun tapHomepageSignIn() {
        clickVisibleHomeSignIn()
    }

    private fun clickVisibleHomeSignIn() {
        val deadline = System.currentTimeMillis() + (Timeouts.LOGIN_HOME_SIGN_IN * 1000)
        while (System.currentTimeMillis() < deadline) {
            val locator = firstProbeVisible(HomeSignInLocators.homepageSignInButtons)
            if (locator != null) {
                FrameworkLog.debug("Tapping homepage Sign In: $locator")
                click(locator)
                return
            }
            if (waitForAnyVisible(HomeSignInLocators.homepageSignInButtons, Timeouts.PROBE)) {
                val found = firstProbeVisible(HomeSignInLocators.homepageSignInButtons)
                if (found != null) {
                    click(found)
                    return
                }
            }
            Thread.sleep(Timeouts.POLL_INTERVAL_MS)
        }
        Assert.fail(
            "No homepage Sign In button found. Tried locators: " +
                HomeSignInLocators.homepageSignInButtons.joinToString()
        )
    }

    @Step("Verifying login screen is displayed")
    fun verifyLoginScreenDisplayed() {
        Assert.assertTrue(
            isDisplayed(emailField),
            "Email field not displayed"
        )
    }
}
