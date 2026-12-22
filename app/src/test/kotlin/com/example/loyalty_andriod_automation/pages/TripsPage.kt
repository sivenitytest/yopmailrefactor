package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.Timeouts
import com.example.loyalty_andriod_automation.utils.StepLog
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert

class TripsPage(
    driver: AndroidDriver
) : BasePage(driver) {

    private val tripsTitle =
        By.xpath(AppConstants.xpathByResourceId("trips_title"))

    private val tripsTab =
        By.xpath(
            "//*[contains(@resource-id, ':id/trips') or @content-desc='Trips' " +
                "or (contains(@resource-id, 'navigation_bar_item_small_label_view') and @text='Trips')]"
        )

    private val tripsHeader =
        By.xpath("//*[contains(@text, 'Trips')]")

    /** Trips screen text; excludes bottom-navigation "Trips" (sign-in E2E only). */
    private val tripsHeaderTextSignInFlow =
        By.xpath(
            "//*[contains(@text, 'Trips') and not(contains(@resource-id, 'navigation_bar')) " +
                "and not(contains(@resource-id, 'bottom_navigation'))]"
        )

    private val currentTripConfirmationNumber =
        By.xpath(AppConstants.xpathByResourceId("current_trip_confirmation_number"))

    private val reservationAttachedMessage =
        By.xpath("//*[contains(@text, 'The reservation is added to your profile.')]")

    private val tripsScreenLocators =
        listOf(tripsTitle, tripsHeader, tripsTab)

    private val tripsScreenSignInLocators =
        listOf(tripsTitle, tripsHeaderTextSignInFlow, currentTripConfirmationNumber)

    @Step("Waiting for Trips page")
    fun waitForTripsPage(timeoutSeconds: Long = Timeouts.LANDING_PAGE) {
        if (!waitForAnyVisible(tripsScreenLocators, timeoutSeconds)) {
            Assert.fail("Trips page was not displayed within ${timeoutSeconds}s")
        }
    }

    @Step("Verifying Trips page is displayed (trips_title)")
    fun verifyTripsPageDisplayed() {
        waitForTripsPage()
        Assert.assertTrue(
            isAnyVisibleNow(tripsScreenLocators),
            "Trips page title (trips_title) was not displayed"
        )
    }

    /**
     * Legacy check for attach-to-profile copy. Not used in current Trips E2E tests;
     * kept for possible future use.
     */
    @Deprecated("Use verifyTripsPageDisplayed() for Trips E2E; kept for optional profile message checks")
    @Step("Verifying reservation attached message")
    fun verifyReservationAttachedToProfile() {
        waitForTripsPage()
        Assert.assertTrue(
            isDisplayedOptional(reservationAttachedMessage, timeout = Timeouts.BRIEF),
            "Expected message: 'The reservation is added to your profile.'"
        )
    }

    @Step("Opening Trips tab if needed")
    fun openTripsTabIfNeeded() {
        if (!isAnyVisibleNow(listOf(tripsHeader, tripsTitle))) {
            if (isVisibleNow(tripsTab) || isDisplayedOptional(tripsTab, timeout = Timeouts.PROBE)) {
                click(tripsTab)
            }
        }
        waitForTripsPage()
    }

    @Step("Waiting for Trips page (sign-in E2E)")
    fun waitForTripsPageSignInFlow(timeoutSeconds: Long = Timeouts.LANDING_PAGE) {
        if (!waitForAnyVisible(tripsScreenSignInLocators, timeoutSeconds)) {
            Assert.fail(
                "Trips page was not displayed within ${timeoutSeconds}s (sign-in flow). " +
                    "Expected trips_title, Trips screen text, or current_trip_confirmation_number"
            )
        }
    }

    @Step(
        "Verifying Trips page (sign-in E2E): trips_title, Trips text, or current_trip_confirmation_number"
    )
    fun verifyTripsPageDisplayedSignInFlow() {
        waitForTripsPageSignInFlow()

        when {
            isVisibleNow(tripsTitle) -> StepLog.info("Trips sign-in flow verified via trips_title")
            isVisibleNow(tripsHeaderTextSignInFlow) ->
                StepLog.info("Trips sign-in flow verified via Trips text (excluding bottom nav)")
            isVisibleNow(currentTripConfirmationNumber) ->
                StepLog.info("Trips sign-in flow verified via current_trip_confirmation_number")
            else -> Assert.fail(
                "Trips page was not displayed: expected trips_title, Trips text, or " +
                    "current_trip_confirmation_number"
            )
        }
    }
}
