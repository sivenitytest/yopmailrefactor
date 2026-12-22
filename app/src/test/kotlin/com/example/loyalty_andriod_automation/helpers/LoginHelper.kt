package com.example.loyalty_andriod_automation.helpers

import com.example.loyalty_andriod_automation.config.Timeouts
import com.example.loyalty_andriod_automation.pages.LandingPage
import com.example.loyalty_andriod_automation.pages.LoginPage
import com.example.loyalty_andriod_automation.testdata.TestData
import com.example.loyalty_andriod_automation.testdata.User
import com.example.loyalty_andriod_automation.utils.StepLog
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.testng.Assert

object LoginHelper {

    @Step("Logging in as {email}")
    fun login(
        driver: AndroidDriver,
        email: String = TestData.Login.email,
        password: String = TestData.Login.password
    ): LandingPage {
        val loginPage = LoginPage(driver)
        val landingPage = LandingPage(driver)

        StepLog.step("Prepare signed-out home and open login screen (Sign In ≤ ${Timeouts.LOGIN_HOME_SIGN_IN}s)")
        loginPage.prepareForLogin()
        loginPage.openLoginScreenIfNeeded()



        StepLog.step("Enter credentials and sign in")
        loginPage.enterEmail(email)
        loginPage.enterPassword(password)
        loginPage.tapSignIn()

        StepLog.step("Wait for signed-in landing page")
        if (landingPage.hasLoginErrorVisible()) {
            Assert.fail("Login failed — error message shown on screen. Check credentials and environment.")
        }

        val landed = landingPage.waitForLandingPage()
        if (!landed) {
            if (landingPage.hasLoginErrorVisible()) {
                Assert.fail("Login failed — error message shown after sign in.")
            }
            if (landingPage.isLoginScreenOpen()) {
                Assert.fail("Still on login screen after sign in — submit may not have completed.")
            }
            Assert.fail("Landing page not displayed after login. See timeout diagnostics in test output.")
        }
        StepLog.info("Signed-in landing page is displayed")

        return landingPage
    }

    @Step("Logging in as {user.email}")
    fun login(driver: AndroidDriver, user: User): LandingPage {
        return login(driver, user.email, user.password)
    }
}
