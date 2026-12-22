package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.Timeouts
import io.appium.java_client.AppiumBy
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert

class ReviewReservationPage(driver: AndroidDriver) : BasePage(driver) {

    private val pageTitleByResourceId =
        By.xpath(AppConstants.xpathByResourceId("review_reservation_title_text_view"))

    private val pageTitleByText =
        By.xpath("//*[contains(@text, 'Review Reservation')]")

    private val paymentInfoSection =
        By.xpath(AppConstants.xpathByResourceId("item_review_reservation_payment_info_layout"))

    private val paymentInfoSectionUiAutomator =
        AppiumBy.androidUIAutomator(
            "new UiSelector().resourceId(\"${AppConstants.resourceId("item_review_reservation_payment_info_layout")}\")"
        )

    /** Legacy header text view — fallback if layout row is not tappable. */
    private val paymentInfoHeaderFallback =
        By.xpath(AppConstants.xpathByResourceId("review_reservation_payment_info_header_text_view"))

    private val guestInfoHeader =
        By.xpath(AppConstants.xpathByResourceId("review_reservation_guest_info_header_text_view"))

    private val bookNowButton =
        By.xpath(AppConstants.xpathByResourceId("review_reservation_book_now_button"))

    private val paymentCardMissingMessage =
        By.xpath(
            "//*[contains(@text, 'card on file') or contains(@text, 'update your card')]"
        )

    fun isPaymentCardMissing(): Boolean {
        return isDisplayedOptional(paymentCardMissingMessage, timeout = Timeouts.QUICK)
    }

    @Step("Verifying payment method is on file")
    fun verifyPaymentMethodOnFile() {
        waitForReviewReservationPage()
        Assert.assertFalse(
            isPaymentCardMissing(),
            "Payment information was not saved — Review Reservation still shows no card on file"
        )
    }

    fun isReviewReservationPageDisplayed(): Boolean {
        return isDisplayedOptional(pageTitleByText, timeout = Timeouts.QUICK)
            || isDisplayedOptional(bookNowButton, timeout = Timeouts.QUICK)
            || isDisplayedOptional(pageTitleByResourceId, timeout = Timeouts.QUICK)
    }

    @Step("Waiting for Review Reservation page")
    fun waitForReviewReservationPage(timeoutSeconds: Long = Timeouts.DEFAULT) {
        val deadline = System.currentTimeMillis() + (timeoutSeconds * 1000)
        while (System.currentTimeMillis() < deadline) {
            if (isReviewReservationPageDisplayed()) {
                return
            }
            Thread.sleep(Timeouts.POLL_INTERVAL_MS)
        }
        Assert.fail(
            "'Review Reservation' page was not displayed within ${timeoutSeconds}s " +
                "(expected title, Book Now, or review_reservation_title_text_view)"
        )
    }

    @Step("Verifying 'Review Reservation' page is displayed")
    fun verifyReviewReservationPage() {
        waitForReviewReservationPage()
    }

    @Step("Opening Payment Information on Review Reservation")
    fun openPaymentInformationSection() {
        scrollUntilVisible(paymentInfoSection, maxSwipes = 10)

        when {
            isDisplayedOptional(paymentInfoSection, timeout = Timeouts.QUICK) -> {
                println("Opening Payment Information via item_review_reservation_payment_info_layout")
                click(paymentInfoSection)
            }
            isDisplayedOptional(paymentInfoSectionUiAutomator, timeout = Timeouts.QUICK) -> {
                println("Opening Payment Information via UiAutomator resourceId")
                click(paymentInfoSectionUiAutomator)
            }
            else -> {
                println("Payment layout not found — falling back to payment info header")
                scrollUntilVisible(paymentInfoHeaderFallback, maxSwipes = 6)
                click(paymentInfoHeaderFallback)
            }
        }
    }

    @Step("Opening payment section and navigating to Add a card")
    fun openAddCardFromPaymentSection(): AddCardPage {
        openPaymentInformationSection()

        val addCardPage = AddCardPage(driver)
        addCardPage.verifyAddCardPageDisplayed()
        return addCardPage
    }

    @Step("Opening guest information section")
    fun openGuestInformation(): GuestInformationPage {
        scrollUntilVisible(guestInfoHeader)
        click(guestInfoHeader)

        val guestInformationPage = GuestInformationPage(driver)
        guestInformationPage.verifyGuestInformationPageDisplayed()
        return guestInformationPage
    }

    @Step("Submitting booking with Book Now")
    fun submitBookingWithBookNow(): ReservationConfirmationPage {
        scrollUntilVisible(bookNowButton, maxSwipes = 8)
        click(bookNowButton)

        val confirmationPage = ReservationConfirmationPage(driver)
        confirmationPage.verifyReservationConfirmationDisplayed()
        return confirmationPage
    }
}
