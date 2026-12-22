package com.example.loyalty_andriod_automation.tests

import com.example.loyalty_andriod_automation.base.BaseTest
import com.example.loyalty_andriod_automation.pages.AccountPage
import com.example.loyalty_andriod_automation.pages.JoinPage
import com.example.loyalty_andriod_automation.pages.LandingPage
import com.example.loyalty_andriod_automation.testdata.TestData
import org.testng.annotations.Test

class JoinTest : BaseTest() {

    @Test(
        groups = ["sanity", "regression"],
        description = "Verify user registration/join flow"
    )
    fun testJoinMarriottBonvoy() {
        val landingPage = LandingPage(driver)
        val accountPage = AccountPage(driver)
        val joinPage = JoinPage(driver)

        println("Preparing signed out home")
        landingPage.prepareSignedOutHome()

        println("Tapping Account tab")
        landingPage.tapAccountTab()

        println("Clicking Join Marriott Bonvoy link")
        accountPage.clickJoinMarriottBonvoy()

        println("Verifying Join page is displayed")
        joinPage.verifyJoinPageDisplayed()

        println("Filling Join form")
        joinPage.fillJoinForm(TestData.Join.newUser())

        println("Submitting join and waiting for home page")
        joinPage.submitJoinAndWaitForHome(landingPage)
    }
}
