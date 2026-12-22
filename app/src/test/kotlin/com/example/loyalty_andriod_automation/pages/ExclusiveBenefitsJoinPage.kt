package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.Timeouts
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert

/**
 * Post sign-in upsell: complete Bonvoy account with zip and password.
 */
class ExclusiveBenefitsJoinPage(
    driver: AndroidDriver
) : BasePage(driver) {

    private val benefitTitle =
        By.xpath(AppConstants.xpathByResourceId("benefit_title_text_view"))

    private val benefitTitleText =
        By.xpath("//*[@text='Create an Account for Exclusive Benefits']")

    private val zipCodeField =
        By.xpath(AppConstants.xpathByResourceId("join_zip_code_edit_text"))

    private val passwordField =
        By.xpath(AppConstants.xpathByResourceId("join_password_edit_text"))

    private val confirmPasswordField =
        By.xpath(AppConstants.xpathByResourceId("join_confirm_password_edit_text"))

    private val joinMarriottBonvoyButton =
        By.xpath(AppConstants.xpathByResourceId("member_rate_bottom_sheet_join_button"))

    private val signInOnExclusiveBenefits =
        By.xpath(AppConstants.xpathByResourceId("member_rate_bottom_sheet_sign_in_text_view"))

    @Step("Verifying 'Create an Account for Exclusive Benefits' page is displayed")
    fun verifyCreateAccountForExclusiveBenefitsDisplayed() {
        val titles = listOf(benefitTitle, benefitTitleText)
        Assert.assertTrue(
            probeVisible(benefitTitle)
                || probeVisible(benefitTitleText)
                || waitForAnyVisible(titles, Timeouts.BRIEF),
            "'Create an Account for Exclusive Benefits' page was not displayed"
        )
    }

    @Step("Filling zip and password on exclusive benefits join form")
    fun fillZipAndPassword(
        zipCode: String,
        password: String,
        confirmPassword: String = password
    ) {
        scrollUntilVisible(zipCodeField, maxSwipes = 6)
        type(zipCodeField, zipCode)

        scrollUntilVisible(passwordField, maxSwipes = 4)
        type(passwordField, password)

        scrollUntilVisible(confirmPasswordField, maxSwipes = 4)
        type(confirmPasswordField, confirmPassword)
    }

    @Step("Tapping Join Marriott Bonvoy on exclusive benefits page")
    fun tapJoinMarriottBonvoy() {
        hideKeyboardSafely()
        scrollUntilVisible(joinMarriottBonvoyButton, maxSwipes = 6)
        click(joinMarriottBonvoyButton)
    }

    @Step("Tapping Sign In on exclusive benefits page")
    fun tapSignInFromExclusiveBenefits(): LoginPage {
        hideKeyboardSafely()
        scrollUntilVisible(signInOnExclusiveBenefits, maxSwipes = 6)
        click(signInOnExclusiveBenefits)
        return LoginPage(driver)
    }

    @Step("Submitting exclusive benefits join and waiting for Trips")
    fun submitJoinAndWaitForTrips(landingPage: LandingPage): TripsPage {
        tapJoinMarriottBonvoy()
        landingPage.dismissPostJoinNudges()
        val tripsPage = TripsPage(driver)
        tripsPage.waitForTripsPage()
        return tripsPage
    }

    /** Sign-in E2E: dismiss nudges only; app navigates to Trips — do not wait on bottom-nav Trips tab. */
    @Step("Submitting exclusive benefits join and dismissing post-join nudges (sign-in Trips E2E)")
    fun submitJoinAndDismissPostJoinNudges(landingPage: LandingPage): TripsPage {
        tapJoinMarriottBonvoy()
        landingPage.dismissPostJoinNudges()
        return TripsPage(driver)
    }
}
