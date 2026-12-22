package com.example.loyalty_andriod_automation.helpers

import com.example.loyalty_andriod_automation.pages.LandingPage
import com.example.loyalty_andriod_automation.pages.ReservationConfirmationPage
import com.example.loyalty_andriod_automation.config.Timeouts
import com.example.loyalty_andriod_automation.pages.ReviewReservationPage
import com.example.loyalty_andriod_automation.testdata.GuestBookingDetails
import com.example.loyalty_andriod_automation.testdata.TestData
import com.example.loyalty_andriod_automation.utils.StepLog
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step

object TripsGuestBookingHelper {

    data class GuestBookingResult(
        val guestDetails: GuestBookingDetails,
        val confirmationPage: ReservationConfirmationPage
    )

    @Step("Completing guest booking through Reservation Confirmation")
    fun completeGuestBooking(
        driver: AndroidDriver,
        landingPage: LandingPage,
        guestDetails: GuestBookingDetails
    ): GuestBookingResult {
        val book = TestData.Book
        val payment = TestData.Book.Payment

        StepLog.step("Open search from home and enter destination '${book.destinationQuery}'")
        val searchPage = landingPage.tapHomeWhereToSearch()
        searchPage.enterLocationAndSelect(book.destinationQuery, book.destinationSelection)

        StepLog.step("Select stay dates (3 months ahead) and run search")
        searchPage.verifyDatesPageDisplayed()
        searchPage.selectDatesThreeMonthsAway()
        searchPage.clickSaveDates()
        searchPage.clickBookForNights()
        searchPage.verifyYourSearchPageDisplayed()
        searchPage.clickSearchButton()
        searchPage.dismissDefaultCoachMarkIfPresent()
        searchPage.verifySearchResultsDisplayed()
        searchPage.scrollProperties()

        StepLog.step("Choose property '${TestData.Trips.propertyName}' and select room and flexible rate")
        val hotelDetailsPage = searchPage.selectProperty(TestData.Trips.propertyName)
        val roomSelectionPage = hotelDetailsPage.clickSelectRoom()
        val rateSelectionPage = roomSelectionPage.clickViewRates()
        val reviewPage = rateSelectionPage.selectFlexibleRate()
        reviewPage.verifyReviewReservationPage()

        StepLog.step("Add payment card on Review Reservation")
        val addCardPage = reviewPage.openAddCardFromPaymentSection()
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

        StepLog.step("Complete Guest Information (book.guest.* from testdata.properties)")
        val guestInformationPage = reviewPageAfterPayment.openGuestInformation()
        guestInformationPage.fillGuestInformationFromTestData()
        val reviewPageAfterGuest = guestInformationPage.clickSave()

        StepLog.step("Submit booking and verify Reservation Confirmation")
        val confirmationPage = reviewPageAfterGuest.submitBookingWithBookNow()
        confirmationPage.verifyReservationConfirmationDisplayed()

        return GuestBookingResult(guestDetails, confirmationPage)
    }
}
