package com.example.loyalty_andriod_automation.pages

import com.example.loyalty_andriod_automation.config.AppConstants
import com.example.loyalty_andriod_automation.config.Timeouts
import com.example.loyalty_andriod_automation.testdata.TestData
import com.example.loyalty_andriod_automation.utils.FrameworkLog
import com.example.loyalty_andriod_automation.utils.StepLog
import io.appium.java_client.android.AndroidDriver
import io.qameta.allure.Step
import org.openqa.selenium.By
import org.testng.Assert

class GuestInformationPage(
    driver: AndroidDriver
) : BasePage(driver) {

    private val pageTitle =
        By.xpath("//*[contains(@text, 'Guest Information')]")

    private val alternateEmailField =
        By.xpath(AppConstants.xpathByResourceId("guest_info_page_alternate_email_edit_text"))

    private val emailFieldEditable =
        By.xpath(AppConstants.xpathByResourceId("guest_info_page_email_edit_text"))

    /** Alternate first (signed-in flow); then primary guest email field. */


    /** Primary first (guest booking); alternate if present (signed-in). */
    private val emailFieldLocators =
        listOf(emailFieldEditable, alternateEmailField)

    private val firstNameField =
        By.xpath(AppConstants.xpathByResourceId("guest_info_page_first_name_edit_text"))

    private val lastNameField =
        By.xpath(AppConstants.xpathByResourceId("guest_info_page_last_name_edit_text"))

    private val mobilePhoneField =
        By.xpath(AppConstants.xpathByResourceId("guest_info_page_mobile_edit_text"))

    private val streetAddressField =
        By.xpath(AppConstants.xpathByResourceId("guest_info_page_street_address_edit_text"))

    private val cityField =
        By.xpath(AppConstants.xpathByResourceId("guest_info_page_city_edit_text"))

    private val stateDropDownField =
        By.xpath(AppConstants.xpathByResourceId("guest_info_page_state_drop_down_edit_text"))

    private val zipCodeField =
        By.xpath(AppConstants.xpathByResourceId("guest_info_zip_code_edit_text"))

    private val saveButton =
        By.xpath(AppConstants.xpathByResourceId("guest_info_page_done_button"))

    @Step("Verifying 'Guest Information' page is displayed")
    fun verifyGuestInformationPageDisplayed() {
        Assert.assertTrue(
            isDisplayedOptional(pageTitle, timeout = Timeouts.DEFAULT),
            "'Guest Information' page is not displayed"
        )
    }

    /** Fills all guest fields from testdata.properties (`book.guest.*`, including `book.guest.email`). */
    @Step("Filling guest information from testdata.properties (book.guest.*)")
        fun fillGuestInformationFromTestData() {
        Thread.sleep(Timeouts.BRIEF * 1000)
        val guest = TestData.Book.Guest
        fillEmail(guest.email)
        fillIfEditable(firstNameField, guest.firstName)
        fillIfEditable(lastNameField, guest.lastName)
        fillIfEditable(mobilePhoneField, guest.phone, scrollFirst = true)

        scrollUntilVisible(streetAddressField, maxSwipes = 8)
        type(streetAddressField, guest.streetAddress)

        fillIfEditable(cityField, guest.city, scrollFirst = true)
        selectStateIfShown(guest.state)

        scrollUntilVisible(zipCodeField, maxSwipes = 6)
        type(zipCodeField, guest.zipCode)
    }

 /*   @Step("Entering guest email: {email}")
    private fun fillEmail(email: String) {
        require(email.contains("@")) {
            "book.guest.email must be a valid email in testdata.properties, got: $email"
        }
        StepLog.detail("Guest email from book.guest.email: $email")

        for (locator in emailFieldLocators) {
            scrollUntilVisible(locator, maxSwipes = 4)
            if (!isEditableField(locator)) {
                continue
            }
            type(locator, email)
            return
        }

        Assert.fail(
            "No editable email field found for book.guest.email ($email). " +
                "Expected guest_info_page_alternate_email_edit_text or guest_info_page_email_edit_text"
        )
    }
*/

    @Step("Entering guest email: {email}")
    private fun fillEmail(email: String) {
        require(email.contains("@")) {
            "book.guest.email must be a valid email in testdata.properties, got: $email"
        }
        StepLog.detail("Guest email from book.guest.email: $email")
        waitForAnyVisible(emailFieldLocators, timeout = Timeouts.DEFAULT)
        for (locator in emailFieldLocators) {
            if (!isDisplayedOptional(locator, timeout = Timeouts.QUICK)) {
                continue
            }
            if (!isEditableField(locator)) {
                scrollUntilVisible(locator, maxSwipes = 4)
            }
            if (!isEditableField(locator)) {
                continue
            }
            type(locator, email)
            return
        }
        Assert.fail(
            "No editable email field found for book.guest.email ($email). " +
                    "Expected guest_info_page_alternate_email_edit_text or guest_info_page_email_edit_text"
        )
    }
    private fun isEditableField(locator: By): Boolean {
        if (!isVisibleNow(locator) && !isDisplayedOptional(locator, timeout = Timeouts.PROBE)) {
            return false
        }
        return try {
            val element = driver.findElement(locator)
            element.isDisplayed && element.isEnabled
        } catch (_: Exception) {
            false
        }
    }

    private fun fillIfEditable(
        locator: By,
        text: String,
        scrollFirst: Boolean = false
    ) {
        if (scrollFirst) {
            scrollUntilVisible(locator, maxSwipes = 8)
        }
        if (isDisplayedOptional(locator, timeout = Timeouts.QUICK)) {
            type(locator, text)
        } else {
            FrameworkLog.debug("Skipping optional field (not editable on this screen): $locator")
        }
    }

    @Step("Selecting state '{state}' from dropdown")
    fun selectStateIfShown(state: String) {
        val stateVisible = scrollUntilVisible(stateDropDownField, maxSwipes = 8)
            || isDisplayedOptional(stateDropDownField, timeout = Timeouts.QUICK)
        if (!stateVisible) {
            FrameworkLog.debug("State dropdown not shown on Guest Information — skipping")
            return
        }
        click(stateDropDownField)
        val stateOption = By.xpath("//*[@text='$state']")
        click(stateOption)
    }

    @Step("Clicking Save on Guest Information page")
    fun clickSave(): ReviewReservationPage {
        scrollUntilVisible(saveButton, maxSwipes = 4)
        click(saveButton)

        val reviewPage = ReviewReservationPage(driver)
        reviewPage.waitForReviewReservationPage()
        return reviewPage
    }
}
