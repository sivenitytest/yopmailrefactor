package com.example.loyalty_andriod_automation.tests

import com.example.loyalty_andriod_automation.base.BaseTest
import com.example.loyalty_andriod_automation.helpers.LoginHelper
import com.example.loyalty_andriod_automation.pages.AccountPage
import org.testng.annotations.Test

class Login_Account_Promotionoffers_Test : BaseTest() {

    @Test(
        groups = ["regression"],
        description = "Login and verify account promotions and offers page"
    )
    fun loginAndVerifyAccountTab() {
        val landingPage = LoginHelper.login(driver)
        val accountPage = AccountPage(driver)

        println("Clicking Account Tab")
        landingPage.tapAccountTab()

        println("Verifying Account Screen")
        accountPage.verifyAccountScreen()

        println("Scrolling to Promotions and clicking View More")
        accountPage.openPromotionsOffers()
        println("Promotions page opened")
//
        accountPage.verifyPromotionOffersPage()
    }
}
