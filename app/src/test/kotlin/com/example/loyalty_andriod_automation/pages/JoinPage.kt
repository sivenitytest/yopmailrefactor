package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.Timeouts
import com.example.loyalty_andriod_automation.testdata.JoinUser
import io.appium.java_client.AppiumBy
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert

class JoinPage(
    driver: AndroidDriver
) : BasePage(driver) {

    private val joinHeader =
        By.xpath("//android.widget.TextView[@text='${AppConstants.Text.JOIN_MARRIOTT_BONVOY}']")

    // private val firstNameField =
    //    By.xpath("//android.widget.EditText[contains(@text, 'First Name') or @resource-id='com.marriott.mrt_tst:id/join_first_name_edit_text']")

    private val firstNameField = AppiumBy.xpath(
        "//android.view.View[@resource-id=\"first_name_input\"]/android.widget.EditText"
    )
    private val lastNameField = AppiumBy.xpath("//android.view.View[@resource-id=\"last_name_input\"]/android.widget.EditText")

    //    By.xpath("//android.widget.EditText[contains(@text, 'Last Name') or @resource-id='com.marriott.mrt_tst:id/join_last_name_edit_text']")

   // private val zipCodeField =
   //     AppiumBy.xpath("//android.widget.TextView[@text=\"Zip/Postal Code\"]")

    private val zipCodeField =
        AppiumBy.xpath("//android.view.View[@resource-id=\"zip_code_input\"]/android.widget.EditText")

   // private val emailField =
   //   By.xpath("//android.widget.EditText[contains(@text, 'Email Address') or @resource-id='com.marriott.mrt_tst:id/join_email_address_edit_text']")
    private val emailField =
        AppiumBy.xpath("//android.view.View[@resource-id=\"email_input\"]/android.widget.EditText")

    //private val passwordField =
    //    By.xpath("//android.widget.EditText[contains(@text, 'Password') or @resource-id='com.marriott.mrt_tst:id/join_password_edit_text']")
    private val passwordField =
        AppiumBy.xpath("//android.view.View[@resource-id=\"password_input\"]/android.widget.EditText")

    private val confirmPasswordField =
        AppiumBy.xpath("//android.view.View[@resource-id=\"confirm_password_input\"]/android.widget.EditText")

    //private val joinButton =
    //    By.xpath("//android.widget.Button[@text='Join' or @resource-id='com.marriott.mrt_tst:id/join_button']")
    private val joinButton =
        AppiumBy.xpath("//android.view.View[@resource-id=\"join_submit_button\"]/android.widget.Button")
    
    fun isJoinPageDisplayed(): Boolean {
        return isDisplayedOptional(joinHeader, timeout = Timeouts.JOIN_PAGE)
    }

    @Step("Verifying Join Marriott Bonvoy page is displayed")
    fun verifyJoinPageDisplayed() {
        Assert.assertTrue(isJoinPageDisplayed(), "Join Marriott Bonvoy page was not displayed")
    }

    @Step("Filling Join form for {user.firstName} {user.lastName}")
    fun fillJoinForm(user: JoinUser) {
        fillJoinForm(
            firstName = user.firstName,
            lastName = user.lastName,
            email = user.email,
            password = user.password,
            confirmPassword = user.password,
            zipCode = user.zipCode
        )
    }

    @Step("Filling Join form for {firstName} {lastName}")
    fun fillJoinForm(
        firstName: String,
        lastName: String,
        email: String,
        password: String,
        zipCode: String,
        confirmPassword: String = password
    ) {
        type(firstNameField, firstName)
        typeJoinField(lastNameField, lastName)
        typeJoinField(emailField, email)
        typeJoinField(passwordField, password)
        typeJoinField(confirmPasswordField, confirmPassword)
        typeJoinField(zipCodeField, zipCode)
    }

    private fun typeJoinField(locator: By, text: String) {
        scrollUntilVisible(locator)
        type(locator, text)
    }

    @Step("Clicking Join button")
    fun clickJoin() {
        hideKeyboardSafely()
        scrollUntilVisible(joinButton)
        click(joinButton)
    }

    @Step("Submitting join and waiting for home page")
    fun submitJoinAndWaitForHome(landingPage: LandingPage) {
        clickJoin()
        landingPage.dismissPostJoinNudges()
        Assert.assertTrue(
            landingPage.waitForLandingPage(),
            "Home page was not displayed after joining Marriott Bonvoy"
        )
    }

    @Step("Submitting join after guest booking and waiting for Trips")
    fun submitJoinAndWaitForTrips(landingPage: LandingPage): TripsPage {
        clickJoin()
        landingPage.dismissPostJoinNudges()
        val tripsPage = TripsPage(driver)
        tripsPage.waitForTripsPage()
        return tripsPage
    }
}
