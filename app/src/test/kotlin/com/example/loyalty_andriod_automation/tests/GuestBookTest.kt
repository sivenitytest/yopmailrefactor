package com.example.loyalty_andriod_automation.tests

import com.example.loyalty_andriod_automation.base.BaseTest
import com.example.loyalty_andriod_automation.helpers.GuestHelper
import com.example.loyalty_andriod_automation.testdata.TestData
import org.testng.annotations.Test

/**
 * Guest booking flow — implemented step-by-step per test case.
 */
class GuestBookTest : BaseTest() {

    @Test(
        groups = ["regression", "guest-book"],
        description = "Guest book Step 1: tap Where to?, enter destination, verify location suggestions"
    )
    fun guestBook_step1_destinationSuggestionsDisplayed() {
        val landingPage = GuestHelper.prepareGuestHome(driver)

        println("Step 1: Tap search bar / Where to? and enter destination")
        val searchPage = landingPage.tapHomeWhereToSearch()
        searchPage.enterDestination(TestData.Book.destinationQuery)
        searchPage.verifyLocationSuggestionsDisplayed(TestData.Book.destinationQuery)
    }
}
