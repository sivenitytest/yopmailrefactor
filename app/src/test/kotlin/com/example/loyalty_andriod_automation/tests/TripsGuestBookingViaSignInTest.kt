package com.example.loyalty_andriod_automation.tests

import com.example.loyalty_andriod_automation.base.BaseTest
import com.example.loyalty_andriod_automation.config.Timeouts
import com.example.loyalty_andriod_automation.helpers.GuestHelper
import com.example.loyalty_andriod_automation.helpers.TripsGuestBookingHelper
import com.example.loyalty_andriod_automation.pages.BeforeYouGoPage
import com.example.loyalty_andriod_automation.pages.ExclusiveBenefitsJoinPage
import com.example.loyalty_andriod_automation.pages.LandingPage
import com.example.loyalty_andriod_automation.pages.TripsPage
import com.example.loyalty_andriod_automation.testdata.TestData
import com.example.loyalty_andriod_automation.utils.StepLog
import org.testng.annotations.Test

class TripsGuestBookingViaSignInTest : BaseTest() {

    @Test(
        groups = ["regression", "trips", "trips-signin"],
        description = "Guest booking attaches to Trips via Sign-in on Exclusive Benefits"
    )
    fun guestBookingAttachesToTripsViaSignIn() {
        StepLog.step("Launch app as guest and complete booking through confirmation")
        val landingPage = GuestHelper.launchAppToGuestHomeForTrips(driver)
        val guestDetails = TestData.Trips.existingMemberGuestBookingDetails()

        val booking = TripsGuestBookingHelper.completeGuestBooking(
            driver = driver,
            landingPage = landingPage,
            guestDetails = guestDetails
        )

        StepLog.step("Tap Done on Reservation Confirmation")
        val confirmationPage = booking.confirmationPage
        confirmationPage.tapDone()

        StepLog.step("Handle 'Before you go' popup if shown (optional sign-in)")
        val beforeYouGoPage = BeforeYouGoPage(driver)
        if (beforeYouGoPage.isBeforeYouGoPopupDisplayed(timeout = Timeouts.SHORT)) {
            val loginPage = beforeYouGoPage.chooseSignIn()
            loginPage.enterEmail(TestData.Login.email)
            loginPage.enterPassword(TestData.Login.password)
            loginPage.tapSignIn()
        } else {
            StepLog.info("'Before you go' popup not shown — continuing to Exclusive Benefits")
        }

        StepLog.step("Complete Exclusive Benefits and sign in to attach reservation to Trips")
        val exclusiveBenefitsPage = ExclusiveBenefitsJoinPage(driver)
        exclusiveBenefitsPage.verifyCreateAccountForExclusiveBenefitsDisplayed()

        exclusiveBenefitsPage.fillZipAndPassword(
            zipCode = TestData.Join.zipCode,
            password = TestData.Join.password
        )

        val loginPageFromExclusiveBenefits = exclusiveBenefitsPage.tapSignInFromExclusiveBenefits()
        loginPageFromExclusiveBenefits.enterEmail(booking.guestDetails.email)
        loginPageFromExclusiveBenefits.enterPassword(TestData.Join.password)
        loginPageFromExclusiveBenefits.tapSignIn()

        StepLog.step("Verify reservation appears on Trips")
        LandingPage(driver).dismissPostLoginOverlays()
        TripsPage(driver).verifyTripsPageDisplayedSignInFlow()
    }
}
