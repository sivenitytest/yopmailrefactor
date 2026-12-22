package com.example.loyalty_andriod_automation.tests

import com.example.loyalty_andriod_automation.base.BaseTest
import com.example.loyalty_andriod_automation.pages.LandingPage
import com.example.loyalty_andriod_automation.pages.LoginPage
import com.example.loyalty_andriod_automation.testdata.TestData
import com.example.loyalty_andriod_automation.utils.StepLog
import org.testng.annotations.Test

class SignInTest : BaseTest() {

    @Test(
        groups = ["sanity"],
        description = "Launch app, tap Sign In, enter credentials, and submit (no sign-out prep)"
    )
    fun signInFromHome() {
        val landingPage = LandingPage(driver)
        val loginPage = LoginPage(driver)

      //  StepLog.step("Launch app")
      //  landingPage.waitForAppReady()

        StepLog.step("Tap Sign In, enter credentials, and sign in")
        loginPage.openLoginScreenIfNeeded()
        loginPage.enterEmail(TestData.Login.email)
        loginPage.enterPassword(TestData.Login.password)
        loginPage.tapSignIn()

        landingPage.verifyLandingPageDisplayed()
    }
}
