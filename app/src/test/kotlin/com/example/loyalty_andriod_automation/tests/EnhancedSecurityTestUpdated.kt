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

/**
 * Faster post-login path: Home tab → Account tab → Profile (vs member-header menu in [EnhancedSecurityTest]).
 */
class EnhancedSecurityTestUpdated : BaseTest() {

    @Test(
        groups = ["regression", "enhanced-security-updated"],
        description = "Sign in, Home → Account → Enhanced Security, OTP via Yopmail (updated navigation)"
    )
    fun signInAndEnableEnhancedSecurityViaAccountTab() {
        val landingPage = LandingPage(driver)
        val loginPage = LoginPage(driver)
        val confirmationCodePage = ConfirmationCodePage(driver)

        StepLog.step("Tap Sign In, enter credentials, and sign in")
        loginPage.openLoginScreenImmediately()
        loginPage.enterEmail(TestData.Login.email)
        loginPage.enterPassword(TestData.Login.password)
        loginPage.tapSignIn()

        StepLog.step("Home tab → Account → Profile → Security → Enhanced Security → Send code")
        landingPage.enableEnhancedSecurityViaAccountTab()

        StepLog.step("Wait 5 seconds for MFA email to arrive in Yopmail")
        Thread.sleep(5_000)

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

      //  StepLog.step("Verify two-step verification is enabled")
      //  confirmationCodePage.verifyTwoStepVerificationTurnedOn()

        StepLog.step("Return to Marriott app and stay in app (close Chrome)")
        YopmailChromeHelper(driver).returnToMarriottApp()
    }
}
