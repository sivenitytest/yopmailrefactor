package com.example.loyalty_andriod_automation.tests

import com.example.loyalty_andriod_automation.base.BaseTest
import com.example.loyalty_andriod_automation.helpers.LoginHelper
import com.example.loyalty_andriod_automation.pages.AccountPage
import org.testng.annotations.Test

class LoginTest : BaseTest() {

    @Test(
        groups = ["sanity"],
        description = "Verify successful login and navigation to Account tab"
    )
    fun loginAndVerifyAccountTab() {
        val landingPage = LoginHelper.login(driver)
        val accountPage = AccountPage(driver)

        println("Clicking Account Tab")
        landingPage.tapAccountTab()

        println("Verifying Account Screen")
        accountPage.verifyAccountScreen()

       /* println("Scrolling to Promotions and clicking View More") */
        /* accountPage.openPromotionsOffers() */
        /*  println("Promotions page opened")   */
    }
}
