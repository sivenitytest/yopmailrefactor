package com.example.loyalty_andriod_automation.helpers

import com.example.loyalty_andriod_automation.pages.LandingPage
import com.example.loyalty_andriod_automation.utils.StepLog
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step

object GuestHelper {

    @Step("Preparing guest home screen for booking")
    fun prepareGuestHome(driver: AndroidDriver): LandingPage {
        val landingPage = LandingPage(driver)

        StepLog.step("Wait for app ready and complete guest onboarding")
        landingPage.waitForAppReady()
        landingPage.completeOnboardingAsGuestIfNeeded()
        landingPage.dismissCommonOverlaysQuick()
        landingPage.verifyGuestHomeDisplayed()

        StepLog.info("Guest home is ready for booking")
        return landingPage
    }

    /**
     * Trips E2E: not signed in → Skip onboarding → signed-out Home → Continue as guest.
     */
    @Step("Launch app to guest-ready Home (Skip + Continue as guest)")
    fun launchAppToGuestHomeForTrips(driver: AndroidDriver): LandingPage {
        val landingPage = LandingPage(driver)

        StepLog.step("Prepare signed-out guest home (Skip onboarding / Continue as guest if needed)")
        landingPage.waitForAppReady()

        if (landingPage.isGuestSearchReady()) {
            StepLog.info("Guest search bar already visible — skipping onboarding path")
        } else {
            landingPage.reachSignedOutGuestHomeForTrips()
        }

        if (!landingPage.isGuestSearchReady()) {
            landingPage.verifyGuestHomeDisplayed()
        }
        StepLog.info("Signed-out home is ready for Trips guest booking")
        return landingPage
    }
}
