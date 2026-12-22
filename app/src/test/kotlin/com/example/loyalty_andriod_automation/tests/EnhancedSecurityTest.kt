package com.example.loyalty_andriod_automation.tests

import com.example.loyalty_andriod_automation.base.BaseTest
import com.example.loyalty_andriod_automation.helpers.EmailOtpHelper
import com.example.loyalty_andriod_automation.helpers.YopmailChromeHelper
import com.example.loyalty_andriod_automation.pages.ConfirmationCodePage
import com.example.loyalty_andriod_automation.pages.LandingPage
import com.example.loyalty_andriod_automation.pages.LoginPage
import com.example.loyalty_andriod_automation.testdata.TestData
import com.example.loyalty_andriod_automation.utils.StepLog
import org.testng.annotations.Test

class EnhancedSecurityTest : BaseTest() {

    @Test(
        groups = ["regression"],
        description = "Sign in, enable Enhanced Security, and complete email OTP via Yopmail"
    )
    fun signInAndEnableEnhancedSecurity() {
        val landingPage = LandingPage(driver)
        val loginPage = LoginPage(driver)
        val confirmationCodePage = ConfirmationCodePage(driver)

        StepLog.step("Tap Sign In, enter credentials, and sign in")
        loginPage.openLoginScreenImmediately()
        loginPage.enterEmail(TestData.Login.email)
        loginPage.enterPassword(TestData.Login.password)
        loginPage.tapSignIn()

        landingPage.verifyLandingPageDisplayed()

        StepLog.step("Profile → Security → Enhanced Security → Send code")
        landingPage.enableEnhancedSecurity()

        StepLog.step("Wait for verification code screen")
        confirmationCodePage.waitForVerificationScreen()

        StepLog.step("Open Yopmail in Chrome, read OTP, return to app")
        val verificationCode = EmailOtpHelper.waitForVerificationCode(
            driver = driver,
            email = TestData.Login.email
        )
        confirmationCodePage.enterCodeAndVerify(verificationCode)

        StepLog.step("Dismiss update-phone prompt if shown")
        confirmationCodePage.skipUpdatePhoneIfShown()

        StepLog.step("Verify two-step verification is enabled")
        confirmationCodePage.verifyTwoStepVerificationTurnedOn()

        StepLog.step("Return to Marriott app and stay in app (close Chrome)")
        YopmailChromeHelper(driver).returnToMarriottApp()
    }
}