package com.example.loyalty_andriod_automation.tests

import com.example.loyalty_andriod_automation.base.BaseTest
import com.example.loyalty_andriod_automation.helpers.LoginHelper
import com.example.loyalty_andriod_automation.config.Timeouts
import com.example.loyalty_andriod_automation.pages.ReviewReservationPage
import com.example.loyalty_andriod_automation.testdata.TestData
import com.example.loyalty_andriod_automation.utils.StepLog
import org.testng.annotations.Test

class Book_Room_Test : BaseTest() {

    @Test(
        groups = ["regression"],
        description = "End-to-end booking flow through reservation confirmation"
    )
    fun testBookRoomFlow() {
        StepLog.step("Sign in with member credentials")
        val landingPage = LoginHelper.login(driver)

        StepLog.step("Open Book tab and search destination")
        val searchPage = landingPage.tapBookTab()
        searchPage.enterLocationAndSelect(
            TestData.Book.destinationQuery,
            TestData.Book.destinationSelection
        )
        searchPage.verifyDatesPageDisplayed()

        StepLog.step("Select today and tomorrow, then search")
        searchPage.selectTodayAndTomorrow()
        searchPage.clickSaveDates()
        searchPage.clickBookForNights()
        searchPage.verifyYourSearchPageDisplayed()
        searchPage.clickSearchButton()
        searchPage.scrollProperties()

        StepLog.step("Select property, room, and rate")
        val hotelDetailsPage = searchPage.selectProperty(TestData.Trips.propertyName)
        val roomSelectionPage = hotelDetailsPage.clickSelectRoom()
        val rateSelectionPage = roomSelectionPage.clickViewRates()
        val reviewPage = rateSelectionPage.clickSelectRate()
        reviewPage.verifyReviewReservationPage()

        StepLog.step("Add payment card")
        val addCardPage = reviewPage.openAddCardFromPaymentSection()
        val payment = TestData.Book.Payment
        addCardPage.fillCardDetails(
            cardNumber = payment.cardNumber,
            nameOnCard = payment.nameOnCard,
            expiration = payment.expiration,
            cvv = payment.cvv,
            zipPostalCode = payment.zipPostalCode
        )

        val reviewPageAfterPayment = ReviewReservationPage(driver)
        reviewPageAfterPayment.waitForReviewReservationPage(timeoutSeconds = Timeouts.PAYMENT_SAVE)
        reviewPageAfterPayment.verifyPaymentMethodOnFile()

        StepLog.step("Complete Guest Information and submit booking")
        val guestInformationPage = reviewPageAfterPayment.openGuestInformation()
        guestInformationPage.fillGuestInformationFromTestData()
        val reviewPageAfterGuest = guestInformationPage.clickSave()

        val confirmationPage = reviewPageAfterGuest.submitBookingWithBookNow()

        StepLog.step("Tap Done on Reservation Confirmation")
        confirmationPage.tapDone()
    }
}
